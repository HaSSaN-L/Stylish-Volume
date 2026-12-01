package app.volumestyles;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.hardware.display.DisplayManager;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
import rikka.shizuku.Shizuku;

public final class MixerService extends Service {
    public static volatile MixerService instance;
    public volatile List<AppRow> rows = Collections.emptyList();
    public volatile List<String> activeTokens = Collections.emptyList();
    private final ActiveAppTracker activeTracker = new ActiveAppTracker();
    public volatile String status = "Connecting to Shizuku / Sui...";
    public volatile String detail = "";
    public volatile boolean ready;
    private volatile IAudioBridge bridge;
    private final AppVolumeSession appVolumeSession=new AppVolumeSession();
    private boolean binding;
    public volatile boolean mediaMuted;
    private final RecentApps<AppRow> recent = new RecentApps<>();
    private final java.util.concurrent.atomic.AtomicBoolean refreshQueued = new java.util.concurrent.atomic.AtomicBoolean();
    private volatile boolean closing;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor();
    private WindowManager windows;
    private Context overlayContext;
    private PanelView panel;
    private String viewportKey="";
    private void queueViewportRefresh(){main.removeCallbacks(refreshViewport);main.post(refreshViewport);}
    private final ComponentCallbacks overlayConfiguration=new ComponentCallbacks(){
        @Override public void onConfigurationChanged(Configuration config){queueViewportRefresh();}
        @Override public void onLowMemory(){}
    };
    private final Runnable refreshViewport=()->{
        if(panel==null)return;PanelViewport v=PanelViewport.read(overlayContext);
        String key=v.left+":"+v.top+":"+v.right+":"+v.bottom+":"+overlayContext.getResources().getDisplayMetrics().density;
        if(!key.equals(viewportKey)){viewportKey=key;panel.reload();refreshPanelLayout();}
    };
    private final DisplayManager.DisplayListener displayListener=new DisplayManager.DisplayListener(){
        public void onDisplayAdded(int id){}public void onDisplayRemoved(int id){}
        public void onDisplayChanged(int id){queueViewportRefresh();}
    };
    private ScrollView panelWindow;
    private OverlayPanelWindow overlayWindow;
    private final Set<OverlayPanelWindow> closingWindows=new HashSet<>();
    private final java.util.function.Consumer<Boolean> blurChanged=value->main.post(()->{Diagnostics.event(this,"blur","System window blur enabled="+value);if(panel!=null)panel.refreshSurface();refreshPanelLayout();});
    private final Runnable hidePanel = this::hide;
    private boolean inCall;
    private final Runnable callTick=new Runnable(){public void run(){if(closing)return;syncCallState();main.postDelayed(this,500);}};
    private void syncCallState(){
        boolean active=CallState.active(getSystemService(android.media.AudioManager.class).getMode());if(active==inCall)return;inCall=active;
        if(panel!=null){panel.reload();refreshPanelLayout();}
        if(active&&prefs(this).getBoolean("enabled",false)&&Settings.canDrawOverlays(this))show();
    }
    private Shizuku.UserServiceArgs args;
    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            if (closing) return;
            bridge = IAudioBridge.Stub.asInterface(binder);
            binding = false;Diagnostics.event(MixerService.this,"audio","Audio bridge connected");
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            bridge = null; binding = false; ready = false;
            rows = Collections.emptyList();
            status = "Connection lost - waiting for Shizuku / Sui";Diagnostics.event(MixerService.this,"audio","Audio bridge disconnected");
        }
    };
    private final Shizuku.OnBinderReceivedListener received = () -> main.post(this::bind);
    private final Shizuku.OnBinderDeadListener dead = () -> main.post(() -> {
        bridge = null; binding = false; ready = false; rows = Collections.emptyList();
        status = "Start Shizuku or Sui to reconnect";Diagnostics.event(this,"Shizuku","Binder connection lost");
    });

    public static android.content.SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("volume_styles", MODE_PRIVATE);
    }

    @Override public void onCreate() {
        super.onCreate();
        instance = this;Diagnostics.event(this,"mixer","Service started; per-app volume="+PerAppVolume.enabled(this));
        activeTracker.remember("a:"+prefs(this).getString("last_audio_package",""));
        activeTracker.remember("a:"+prefs(this).getString("recent_audio_package",""));
        overlayContext=Build.VERSION.SDK_INT>=30?createDisplayContext(getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY)).createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,null):this;
        overlayContext=Ui.panel(overlayContext);
        overlayContext.registerComponentCallbacks(overlayConfiguration);
        windows=overlayContext.getSystemService(WindowManager.class);
        getSystemService(DisplayManager.class).registerDisplayListener(displayListener,main);
        if(Build.VERSION.SDK_INT>=31)windows.addCrossWindowBlurEnabledListener(blurChanged);
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel("mixer", "Automatic app mixer", NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this, 1, new Intent(this, MixerService.class).setAction("STOP"), PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(this, "mixer").setSmallIcon(R.drawable.ic_volume)
            .setContentTitle("Stylish Volume enabled").setContentText("Your volume panel is running")
            .setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null, "Turn off", stop).build()).build();
        startForeground(1, notification);
        args = new Shizuku.UserServiceArgs(new ComponentName(this, AudioBridge.class))
            .daemon(false).processNameSuffix("audio").debuggable(false).version(23);
        Shizuku.addBinderReceivedListenerSticky(received);
        Shizuku.addBinderDeadListener(dead);
        worker.scheduleWithFixedDelay(this::refresh, 0, 700, TimeUnit.MILLISECONDS);
        main.post(callTick);
    }

    private void bind() {
        if (closing || binding || bridge != null || !PerAppVolume.enabled(this)) return;
        if (!Shizuku.pingBinder()) { status = "Start Shizuku or Sui, then grant access"; return; }
        try {
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                status = "Shizuku permission required"; return;
            }
            binding = true;
            status = "Connecting audio service...";
            Shizuku.bindUserService(args, connection);
        } catch (Exception error) {
            binding = false;
            status = "Could not connect";
            detail = error.toString();Diagnostics.error(this,"audio connection",error);
        }
    }

    private void refresh() {
        if (closing) return;
        if(!PerAppVolume.enabled(this)){
            ready=false;rows=Collections.emptyList();activeTokens=Collections.emptyList();
            try{appVolumeSession.restore();status="Volume panel enabled";detail="Per-app volume is off. System sliders remain available.";}
            catch(Exception error){status="Restoring app volume...";detail=error.toString();Diagnostics.error(this,"restore app volume",error);}
            main.post(()->{if(panel!=null){panel.update();refreshPanelLayout();}});return;
        }
        IAudioBridge remote = bridge;
        if (remote == null) { main.post(this::bind); return; }
        try {
            JSONObject levels = new JSONObject().put("_user", android.os.Process.myUid() / 100000);
            PackageManager packages = getPackageManager();
            // Store preferences by package, resolving fresh UIDs after app updates/reinstalls.
            for (Map.Entry<String, ?> item : prefs(this).getAll().entrySet()) {
                if (!item.getKey().startsWith("level:")) continue;
                String name = item.getKey().substring(6);
                try {
                    int uid = packages.getApplicationInfo(name, 0).uid;
                    levels.put(Integer.toString(uid), ((Number) item.getValue()).floatValue() / 100f);
                } catch (PackageManager.NameNotFoundException ignored) { }
            }
            JSONObject response = new JSONObject(appVolumeSession.snapshot(remote,levels.toString()));
            if (!response.optBoolean("ok")) {
                ready = false; rows = Collections.emptyList(); status = "Audio control unavailable on this device";
                detail = response.optString("error");Diagnostics.event(this,"audio control",detail);
                main.post(() -> { if (panel != null) { panel.update(); refreshPanelLayout(); } });
                return;
            }
            List<AppRow> next = new ArrayList<>();
            JSONArray active = response.getJSONArray("apps");
            for (int i = 0; i < active.length(); i++) {
                JSONObject row = active.getJSONObject(i);
                if(row.optInt("errors")>0)Diagnostics.event(this,"player control",row.optString("lastError","Some app players could not be controlled"));
                int uid = row.getInt("uid");
                // Only display apps in our Android user profile.
                if (uid / 100000 != android.os.Process.myUid() / 100000) continue;
                String[] names = packages.getPackagesForUid(uid);
                String name = names == null || names.length == 0 ? null : names[0];
                if (name == null) continue;
                String label = name;
                try { label = packages.getApplicationLabel(packages.getApplicationInfo(name, 0)).toString(); }
                catch (PackageManager.NameNotFoundException ignored) { }
                next.add(new AppRow(uid, name, label, row.getInt("controllable"), row.getInt("players"), row.getInt("errors"),false,row.optBoolean("playing")));
            }
            android.media.AudioManager audio = getSystemService(android.media.AudioManager.class);
            mediaMuted = audio.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) == 0;
            next = recent.merge(next, row -> row.uid,
                row -> new AppRow(row.uid, row.packageName, row.label, 0, 0, 0, true));
            Set<Integer> listed = new HashSet<>();
            for (AppRow row : next) listed.add(row.uid);
            // Persist the last audio apps across service restarts, without a time limit.
            for(String key:new String[]{"last_audio_package","recent_audio_package"}){
                String name=prefs(this).getString(key,"");if(name.isEmpty())continue;
                try{
                    android.content.pm.ApplicationInfo info=packages.getApplicationInfo(name,0);
                    if(info.uid/100000!=android.os.Process.myUid()/100000||!listed.add(info.uid))continue;
                    next.add(new AppRow(info.uid,name,packages.getApplicationLabel(info).toString(),0,0,0,true));
                }catch(PackageManager.NameNotFoundException ignored){}
            }
            // A muted app must always have a recovery control, even if its player
            // stops or the client process restarts. Preferences only exist for apps
            // the user previously adjusted; this never lists arbitrary installed apps.
            for (Map.Entry<String, ?> item : prefs(this).getAll().entrySet()) {
                if (!item.getKey().startsWith("level:") || !(item.getValue() instanceof Number)
                    || ((Number) item.getValue()).intValue() != 0) continue;
                String name = item.getKey().substring(6);
                try {
                    android.content.pm.ApplicationInfo info = packages.getApplicationInfo(name, 0);
                    if (info.uid / 100000 != android.os.Process.myUid() / 100000 || !listed.add(info.uid)) continue;
                    next.add(new AppRow(info.uid, name, packages.getApplicationLabel(info).toString(), 0, 0, 0, true));
                } catch (PackageManager.NameNotFoundException ignored) { }
            }

            next.sort(Comparator.comparing(r -> r.label.toLowerCase(Locale.ROOT)));
            List<String> playing=new ArrayList<>(),available=new ArrayList<>();
            for(AppRow row:next){String token="a:"+row.packageName;available.add(token);if(row.playing)playing.add(token);}
            List<String> visible=activeTracker.visible(playing,available);
            List<String> live=new ArrayList<>();for(String token:visible)if(playing.contains(token))live.add(token);
            activeTokens=Collections.unmodifiableList(live);
            Map<String,AppRow> byToken=new HashMap<>();for(AppRow row:next)byToken.put("a:"+row.packageName,row);
            List<AppRow> display=new ArrayList<>();for(String token:visible)if(byToken.containsKey(token))display.add(byToken.get(token));
            rows = Collections.unmodifiableList(display);
            if(!live.isEmpty())rememberPackage("last_audio_package",live.get(0).substring(2));
            for(String token:visible)if(!playing.contains(token)){rememberPackage("recent_audio_package",token.substring(2));break;}
            ready = true;
            status = response.optString("identity") + " connected";
            detail = next.isEmpty() ? "Play media in any app. It will appear automatically." : "Live media apps detected automatically";
            main.post(() -> { if (panel != null) { panel.update(); refreshPanelLayout(); } });
        } catch (Exception error) {
            ready = false; rows = Collections.emptyList();
            status = "Audio connection interrupted"; detail = error.toString();Diagnostics.error(this,"audio polling",error);
            bridge = null; main.post(() -> { binding = false; bind(); });
        }
    }

    public void setLevel(AppRow row, int level) {
        if(!PerAppVolume.enabled(this))return;
        // Android assigns shared UIDs to some packages; they must share a gain.
        String[] names = getPackageManager().getPackagesForUid(row.uid);
        android.content.SharedPreferences.Editor edit = prefs(this).edit();
        if (names != null) for (String name : names) edit.putInt("level:" + name, level);
        edit.apply();
        if (refreshQueued.compareAndSet(false, true)) {
            try { worker.execute(() -> { try { refresh(); } finally { refreshQueued.set(false); } }); }
            catch (RejectedExecutionException ignored) { refreshQueued.set(false); }
        }
    }

    public int level(AppRow row) { return prefs(this).getInt("level:" + row.packageName, 100); }
    private void rememberPackage(String key,String name){if(!name.equals(prefs(this).getString(key,"")))prefs(this).edit().putString(key,name).apply();}

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        if (intent != null && "STOP".equals(intent.getAction())) {
            prefs(this).edit().putBoolean("enabled", false).apply();
            stopSelf();
        } else if (intent != null && "SHOW".equals(intent.getAction())) show();
        return START_NOT_STICKY;
    }

    public void show() {
        Ui.clearBlurPreview(overlayContext);showPanel();
    }
    private void showPanel() {
        if (!prefs(this).getBoolean("enabled",false)||!Settings.canDrawOverlays(this)) return;
        if (panel != null) { panel.refreshSurface();panel.update();refreshPanelLayout();extend();return; }
        panel = new PanelView(overlayContext, true);
        panelWindow = new ScrollView(overlayContext) {
            @Override protected void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);queueViewportRefresh();}
            @Override public boolean dispatchTouchEvent(MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_OUTSIDE||BlurWidthGeometry.surround(e.getActionMasked(),e.getX(),getWidth(),getPaddingLeft())) { hide(); return true; }
                extend(); return super.dispatchTouchEvent(e);
            }
        };
        panelWindow.setFillViewport(false);
        panelWindow.setOverScrollMode(View.OVER_SCROLL_NEVER);
        panelWindow.setVerticalScrollBarEnabled(false);
        panelWindow.addView(panel, new ScrollView.LayoutParams(-1,-2));
        try {
            overlayWindow=new OverlayPanelWindow(overlayContext,panelWindow,panel::expanded,panel::blurBounds,this::hide,closed->{
                closingWindows.remove(closed);
                if(overlayWindow==closed){overlayWindow=null;panel=null;panelWindow=null;main.removeCallbacks(hidePanel);}
            });
            WindowManager.LayoutParams layout=overlayWindow.attributes();place(layout);overlayWindow.show(layout);
            Motion.enter(panelWindow);extend();
        }catch(Exception e){Diagnostics.error(this,"volume panel window",e);if(overlayWindow!=null)overlayWindow.dismiss(false);overlayWindow=null;panel=null;panelWindow=null;Toast.makeText(this,"Allow display over other apps to show the panel",Toast.LENGTH_LONG).show();}
    }

    private void place(WindowManager.LayoutParams layout) {
        // Background blur belongs to the floating window bounds; never blur/dim the whole screen.
        layout.flags&=~(WindowManager.LayoutParams.FLAG_DIM_BEHIND|WindowManager.LayoutParams.FLAG_BLUR_BEHIND);layout.dimAmount=0;
        PanelViewport viewport=PanelViewport.read(overlayContext);
        int gap=PanelViewport.horizontalInset(Ui.dp(overlayContext,PanelOptions.inset(this)),viewport.width(),Ui.dp(overlayContext,48));
        int safe=Ui.dp(overlayContext,6);
        layout.flags|=WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        if(Build.VERSION.SDK_INT>=30){layout.setFitInsetsTypes(0);layout.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;}
        else if(Build.VERSION.SDK_INT>=28)layout.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        int padding=Ui.blurPadding(overlayContext,panel.expanded());panelWindow.setPadding(padding,0,padding,0);
        layout.width=PanelOptions.fitWidth(Ui.dp(overlayContext,PanelOptions.width(this,panel.expanded()))+padding*2,viewport.width(),gap);
        panelWindow.measure(View.MeasureSpec.makeMeasureSpec(layout.width,View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        layout.height=Math.min(panelWindow.getMeasuredHeight(),Math.max(1,viewport.height()-safe*2));
        boolean leftEdge=PanelOptions.left(this);
        layout.gravity=Gravity.TOP|(leftEdge?Gravity.LEFT:Gravity.RIGHT);
        layout.x=viewport.edgeDistance(gap,leftEdge);
        layout.y=PanelViewport.position(viewport.top,viewport.height(),layout.height,PanelOptions.percent(this),safe);
    }

    public void rebuildPanel() { if(panel!=null) { panel.reload(); refreshPanelLayout(); extend(); } }
    public void resizePanel() { refreshPanelLayout(); extend(); }
    public boolean blurAvailable(){return Build.VERSION.SDK_INT>=31&&windows.isCrossWindowBlurEnabled();}
    public void previewEffects(){Ui.clearBlurPreview(overlayContext);previewPanelEffects(null);}
    public void previewEffects(boolean expanded){Ui.clearBlurPreview(overlayContext);previewPanelEffects(expanded);}
    public void previewBlur(boolean expanded,boolean dragging){Ui.previewBlur(overlayContext,expanded,dragging);previewPanelEffects(expanded);}
    private void previewPanelEffects(Boolean target){if(panel==null)showPanel();if(panel!=null){if(target!=null)panel.previewExpanded(target);else if(!Ui.panelBlur(overlayContext)&&Ui.extendedBlur(overlayContext))panel.previewExpanded(true);panel.refreshSurface();refreshPanelLayout();extend();}}
    public void keepPreview(){if(panel!=null){refreshPanelLayout();extend();}}
    private void refreshPanelLayout() {
        if(panel==null||panelWindow==null||overlayWindow==null)return;
        WindowManager.LayoutParams layout=overlayWindow.attributes();place(layout);overlayWindow.update(layout);
    }
    public void extend() { main.removeCallbacks(hidePanel); main.postDelayed(hidePanel, 8000); }
    public void hide() {
        Ui.clearBlurPreview(overlayContext);
        main.removeCallbacks(hidePanel);
        OverlayPanelWindow old=overlayWindow;overlayWindow=null;panel=null;panelWindow=null;
        if(old!=null){closingWindows.add(old);old.dismiss(!closing);}
    }
    @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);viewportKey="";queueViewportRefresh();}

    @Override public void onDestroy() {
        Diagnostics.event(this,"mixer","Service stopped");closing = true; instance = null; ready = false;
        if(Build.VERSION.SDK_INT>=31)windows.removeCrossWindowBlurEnabledListener(blurChanged);
        getSystemService(DisplayManager.class).unregisterDisplayListener(displayListener);
        overlayContext.unregisterComponentCallbacks(overlayConfiguration);
        main.removeCallbacksAndMessages(null); hide();
        for(OverlayPanelWindow old:new ArrayList<>(closingWindows))old.dismiss(false);
        closingWindows.clear();
        Shizuku.removeBinderReceivedListener(received); Shizuku.removeBinderDeadListener(dead);
        worker.execute(() -> {
            try { appVolumeSession.restore(); } catch (Exception error) { Diagnostics.error(this,"restore on stop",error); }
            try { Shizuku.unbindUserService(args, connection, true); } catch (Exception ignored) { }
        });
        worker.shutdown();
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }

    public static final class AppRow {
        public final int uid, controllable, players, errors;
        public final String packageName, label;
        public final boolean retained, playing;
        AppRow(int uid, String packageName, String label, int controllable, int players, int errors) {
            this(uid, packageName, label, controllable, players, errors, false);
        }
        AppRow(int uid, String packageName, String label, int controllable, int players, int errors, boolean retained) {
            this(uid,packageName,label,controllable,players,errors,retained,false);
        }
        AppRow(int uid,String packageName,String label,int controllable,int players,int errors,boolean retained,boolean playing){
            this.playing=playing;
            this.retained = retained;
            this.uid = uid; this.packageName = packageName; this.label = label;
            this.controllable = controllable; this.players = players; this.errors = errors;
        }
    }
}
