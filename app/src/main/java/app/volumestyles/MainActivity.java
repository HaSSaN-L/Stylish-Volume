package app.volumestyles;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import rikka.shizuku.Shizuku;

public final class MainActivity extends Activity {
    private final Handler main = new Handler(Looper.getMainLooper());
    private TextView status, detail, setupState;
    private Switch enabled;
    private PanelView mixer;
    private boolean syncing, pendingEnable;
    private int palette;
    private final Shizuku.OnRequestPermissionResultListener permission = (code, result) -> runOnUiThread(() -> {
        if (result == PackageManager.PERMISSION_GRANTED && pendingEnable) enable();
        else if (result != PackageManager.PERMISSION_GRANTED) toast("Access was not granted. You can try again from setup.");
        pendingEnable = false;
        update();
    });
    private final Runnable tick = new Runnable() {
        @Override public void run() { update(); main.postDelayed(this, 700); }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (!MixerService.prefs(this).getBoolean("v2_theme",false))
            MixerService.prefs(this).edit().putBoolean("v2_theme",true).putInt("style",6).putBoolean("monet",true).apply();
        palette=Ui.palette(this);
        Shizuku.addRequestPermissionResultListener(permission);
        getWindow().setStatusBarColor(Ui.bg(this)); getWindow().setNavigationBarColor(Ui.bg(this));
        getWindow().getDecorView().setSystemUiVisibility(Ui.light(this) ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(Ui.bg(this)); scroll.setFillViewport(true);
        LinearLayout page = Ui.column(this); int p = Ui.dp(this, 24); page.setPadding(p,Ui.dp(this,48),p,Ui.dp(this,36)); scroll.addView(page);
        page.addView(Ui.caption(this, "VOLUME STYLES  /  EARLY ACCESS")); Ui.gap(page, 23);
        page.addView(Ui.text(this, "Your sound.\nYour balance.", 40, Ui.text(this))); Ui.gap(page, 14);
        TextView intro = Ui.text(this, "A volume panel that follows what you play.", 16, Ui.muted(this)); intro.setLineSpacing(Ui.dp(this, 3), 1); page.addView(intro); Ui.gap(page, 30);
        LinearLayout toggleCard = Ui.cardView(this);
        enabled = new Switch(this); enabled.setText("Automatic app mixer"); enabled.setTextSize(18); enabled.setTextColor(Ui.text(this));
        enabled.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}}, new int[]{Ui.accent(this),Ui.muted(this)}));
        toggleCard.addView(enabled); Ui.gap(toggleCard, 12);
        status = Ui.text(this, "", 14, Ui.accent(this)); toggleCard.addView(status); Ui.gap(toggleCard, 8);
        detail = Ui.text(this, "", 13, Ui.muted(this)); toggleCard.addView(detail); page.addView(toggleCard); Ui.gap(page, 28);
        enabled.setOnCheckedChangeListener((button, value) -> {
            if (syncing) return;
            if (value) {
                pendingEnable = true;
                if (hasAccess()) { enable(); pendingEnable = false; }
                else { syncing = true; enabled.setChecked(false); syncing = false; requestAccess(); }
            } else {
                pendingEnable = false;
                MixerService.prefs(this).edit().putBoolean("enabled", false).apply();
                stopService(new Intent(this, MixerService.class));
            }
            update();
        });
        page.addView(Ui.caption(this, "01  /  PANEL STYLE")); Ui.gap(page, 12);
        Spinner styles=new Spinner(this);
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,Ui.STYLES){
            @Override public View getView(int position,View convert,ViewGroup parent){
                TextView v=(TextView)super.getView(position,convert,parent);v.setTextColor(Ui.text(MainActivity.this));v.setTextSize(17);return v;
            }
            @Override public View getDropDownView(int position,View convert,ViewGroup parent){
                TextView v=(TextView)super.getDropDownView(position,convert,parent);v.setTextColor(Ui.text(MainActivity.this));v.setBackgroundColor(Ui.card(MainActivity.this));v.setPadding(24,24,24,24);return v;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        styles.setAdapter(adapter);styles.setSelection(Ui.style(this));styles.setContentDescription("Volume panel style");
        page.addView(styles,new LinearLayout.LayoutParams(-1,Ui.dp(this,56)));
        styles.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> parent){}
            public void onItemSelected(AdapterView<?> parent,View view,int position,long id){
                if(position==Ui.style(MainActivity.this))return;
                MixerService.prefs(MainActivity.this).edit().putInt("style",position).apply();
                if(MixerService.instance!=null)MixerService.instance.hide();recreate();
            }
        });
        Ui.gap(page,12);
        Switch monet=new Switch(this);monet.setText("Wallpaper colors (Monet)");monet.setTextColor(Ui.text(this));
        monet.setChecked(MixerService.prefs(this).getBoolean("monet",true));monet.setEnabled(Build.VERSION.SDK_INT>=31);page.addView(monet);
        page.addView(Ui.text(this,Build.VERSION.SDK_INT>=31?"Uses your wallpaper palette and follows light or dark mode.":"Wallpaper colors need Android 12+. A Material palette is used here.",13,Ui.muted(this)));
        monet.setOnCheckedChangeListener((button,value)->{
            MixerService.prefs(this).edit().putBoolean("monet",value).apply();
            if(MixerService.instance!=null)MixerService.instance.hide();recreate();
        });
        Ui.gap(page,18);
        page.addView(Ui.caption(this,"SLIDER DIRECTION"));
        RadioGroup directions=new RadioGroup(this);directions.setOrientation(LinearLayout.HORIZONTAL);
        RadioButton horizontal=new RadioButton(this);horizontal.setId(View.generateViewId());horizontal.setText("Horizontal");horizontal.setTextColor(Ui.text(this));
        RadioButton vertical=new RadioButton(this);vertical.setId(View.generateViewId());vertical.setText("Vertical");vertical.setTextColor(Ui.text(this));
        directions.addView(horizontal);directions.addView(vertical);directions.check(Ui.vertical(this)?vertical.getId():horizontal.getId());
        directions.setOnCheckedChangeListener((group,id)->{
            MixerService.prefs(this).edit().putBoolean("vertical_sliders",id==vertical.getId()).apply();
            if(MixerService.instance!=null)MixerService.instance.hide();recreate();
        });
        page.addView(directions);Ui.gap(page,12);
        page.addView(Ui.caption(this,"MAIN SLIDER AND VOLUME BUTTONS"));
        Spinner mainStream=new Spinner(this);
        ArrayAdapter<String> streamAdapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,PanelOptions.LABELS){
            @Override public View getView(int position,View convert,ViewGroup parent){
                TextView v=(TextView)super.getView(position,convert,parent);v.setTextColor(Ui.text(MainActivity.this));return v;
            }
            @Override public View getDropDownView(int position,View convert,ViewGroup parent){
                TextView v=(TextView)super.getDropDownView(position,convert,parent);v.setTextColor(Ui.text(MainActivity.this));v.setBackgroundColor(Ui.card(MainActivity.this));v.setPadding(24,24,24,24);return v;
            }
        };
        streamAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mainStream.setAdapter(streamAdapter);mainStream.setSelection(PanelOptions.index(this));mainStream.setContentDescription("Choose main volume slider");
        mainStream.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> parent){}
            public void onItemSelected(AdapterView<?> parent,View view,int position,long id){
                if(position==PanelOptions.index(MainActivity.this))return;
                MixerService.prefs(MainActivity.this).edit().putInt("main_stream",position).apply();
                if(MixerService.instance!=null)MixerService.instance.hide();recreate();
            }
        });
        page.addView(mainStream,new LinearLayout.LayoutParams(-1,Ui.dp(this,52)));
        page.addView(Ui.text(this,"The compact panel and volume buttons control this stream. Expand to show all system and app sliders. Some phones link ring and notification levels.",13,Ui.muted(this)));
        Ui.gap(page,16);
        page.addView(Ui.button(this, "Open floating volume panel", () -> {
            if (!Settings.canDrawOverlays(this)) overlayPermission();
            else if (MixerService.instance == null) toast("Enable the automatic mixer first.");
            else MixerService.instance.show();
        })); Ui.gap(page, 24);
        page.addView(Ui.caption(this, "02  /  LIVE MIXER")); Ui.gap(page, 12);
        mixer = new PanelView(this, false); page.addView(mixer); Ui.gap(page, 28);
        page.addView(Ui.caption(this, "03  /  ONE-TIME SETUP")); Ui.gap(page, 14);
        LinearLayout setup = Ui.cardView(this);
        setup.addView(Ui.text(this, "Connect your audio access", 20, Ui.text(this))); Ui.gap(setup, 10);
        setup.addView(Ui.text(this, "Android 13+: use Shizuku or root. Android 8–12: experimental root support through root-started Shizuku or Sui. After granting access, one switch starts detection.", 14, Ui.muted(this))); Ui.gap(setup, 14);
        setupState = Ui.text(this, "", 13, Ui.accent(this)); setup.addView(setupState); Ui.gap(setup, 10);
        setup.addView(Ui.button(this, "Connect Shizuku / Sui", this::requestAccess));
        setup.addView(Ui.button(this, "Allow floating panel", this::overlayPermission));
        setup.addView(Ui.button(this, "Enable volume-button panel", () -> new AlertDialog.Builder(this)
            .setTitle("Volume-button access")
            .setMessage("Enable Volume Styles buttons in Accessibility settings. It handles volume keys while the mixer is enabled and does not read screen contents. Calls keep normal volume controls. Android may require Allow restricted settings on this app's info page for a sideloaded app.")
            .setPositiveButton("Open settings", (d,w) -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).setNegativeButton("Later", null).show()));
        setup.addView(Ui.button(this,"Allow sound / silent mode changes",()->
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))));
        page.addView(setup); Ui.gap(page, 24);
        page.addView(Ui.text(this, "App sliders scale each app relative to the system media volume. They do not force apps to play together. Apps sharing an Android UID share one level. Compatibility depends on your Android build.", 12, Ui.muted(this))); Ui.gap(page, 14);
        page.addView(Ui.text(this, "On non-root devices, Shizuku usually needs restarting after a reboot. Reopen Volume Styles afterwards. No ads, accounts, audio recording, or network permission.", 12, Ui.muted(this)));
        setContentView(scroll);
        if (MixerService.prefs(this).getBoolean("enabled", false) && MixerService.instance == null) startForegroundService(new Intent(this, MixerService.class));
        update();
    }

    private boolean hasAccess() {
        try { return Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED; }
        catch (Exception ignored) { return false; }
    }
    private void requestAccess() {
        if (!Shizuku.pingBinder()) {
            new AlertDialog.Builder(this).setTitle("Start Shizuku or Sui")
                .setMessage("Install and start Shizuku, then return here and connect. Shizuku supports wireless debugging and root. If Sui is installed and active, it is detected automatically.")
                .setPositiveButton("Open Shizuku", (d,w) -> {
                    Intent launch = getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
                    if (launch != null) startActivity(launch);
                    else startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/download/")));
                }).setNegativeButton("Later", (d,w) -> { pendingEnable = false; }).show();
            return;
        }
        try {
            if (hasAccess()) { if (pendingEnable) { enable(); pendingEnable = false; } else toast("Audio access is already connected."); }
            else Shizuku.requestPermission(10);
        } catch (Exception error) { toast("Could not request access: " + error.getMessage()); }
    }
    private void overlayPermission() {
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
    }
    private void enable() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 20);
        MixerService.prefs(this).edit().putBoolean("enabled", true).apply();
        startForegroundService(new Intent(this, MixerService.class));
    }
    private void update() {
        if (enabled == null) return;
        syncing = true; enabled.setChecked(MixerService.prefs(this).getBoolean("enabled", false)); syncing = false;
        MixerService service = MixerService.instance;
        status.setText(service == null ? "Mixer off" : service.status);
        detail.setText(service == null ? "Enable once. Playing apps appear automatically." : service.detail);
        setupState.setText((hasAccess() ? "✓ Audio access" : "○ Audio access") + "   "
            + (Settings.canDrawOverlays(this) ? "✓ Overlay" : "○ Overlay") + "   "
            + (VolumeKeysService.connected ? "✓ Buttons" : "○ Buttons"));
        mixer.update();
    }
    private void toast(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }
    @Override public void onResume() { super.onResume(); if(palette!=Ui.palette(this)){recreate();return;} main.post(tick); }
    @Override public void onPause() { main.removeCallbacks(tick); super.onPause(); }
    @Override public void onDestroy() { main.removeCallbacks(tick); Shizuku.removeRequestPermissionResultListener(permission); super.onDestroy(); }
}