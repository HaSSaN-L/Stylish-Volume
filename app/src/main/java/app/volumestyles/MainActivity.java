package app.volumestyles;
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
 private final Handler main=new Handler(Looper.getMainLooper());
 private TextView status,detail;
 private Switch enabled;
 private ScrollView content;
 private PanelView mixer;
 private PermissionSetupView permissionSetup;
 private boolean syncing,pendingEnable;
 private int palette;
 private String currentPage="Home";
 private final Shizuku.OnRequestPermissionResultListener permission=(code,result)->runOnUiThread(()->{
  if(result==PackageManager.PERMISSION_GRANTED&&pendingEnable)enable();
  else if(result!=PackageManager.PERMISSION_GRANTED)toast("Access was not granted. Try again from Permissions.");
  pendingEnable=false;if(permissionSetup!=null)permissionSetup.returned();update();
 });
 private final Runnable tick=new Runnable(){public void run(){update();main.postDelayed(this,700);}};
 @Override public void onCreate(Bundle saved){
  setTheme(Ui.light(this)?android.R.style.Theme_Material_Light_NoActionBar:android.R.style.Theme_Material_NoActionBar);
  super.onCreate(saved);
  if(Diagnostics.pending(this))MixerService.prefs(this).edit().putBoolean("enabled",false).apply();
  if(!MixerService.prefs(this).getBoolean("v2_theme",false))MixerService.prefs(this).edit().putBoolean("v2_theme",true).putInt("style",6).putBoolean("monet",true).apply();
  String old=MixerService.prefs(this).getString("panel_order","");
  MixerService.prefs(this).edit().putString("panel_order",PanelOrder.withActiveSlot(old)).apply();
  if(!MixerService.prefs(this).getBoolean("v8_edge",false)){
   int edge=MixerService.prefs(this).contains("panel_inset")?Math.max(0,PanelOptions.inset(this)-10):2;
   MixerService.prefs(this).edit().putBoolean("v8_edge",true).putInt("panel_inset",edge).apply();
  }
  if(saved!=null)currentPage=saved.getString("page","Home");
  palette=Ui.palette(this);Shizuku.addRequestPermissionResultListener(permission);
  permissionSetup=new PermissionSetupView(this,this::requestAccess);
  render(false);
  if(saved!=null){int y=saved.getInt("scroll_y",0);content.post(()->content.scrollTo(0,y));}
  if(Diagnostics.pending(this))main.postDelayed(()->{if(isFinishing()||isDestroyed())return;Diagnostics.acknowledge(this);new AlertDialog.Builder(this).setTitle("Crash details saved").setMessage("Stylish Volume stopped after a crash. You can copy or share the saved log to report it.").setPositiveButton("Open logs",(d,w)->navigate("Diagnostics")).setNegativeButton("Later",null).show();},400);
  if(!Diagnostics.pending(this)&&!MixerService.prefs(this).getBoolean("setup_seen_v4",false)){
   MixerService.prefs(this).edit().putBoolean("setup_seen_v4",true).apply();
   main.postDelayed(()->{if(isFinishing()||isDestroyed())return;new AlertDialog.Builder(this).setTitle("Set up Stylish Volume")
    .setMessage("Review audio access, the floating panel and volume buttons. Granted permissions are skipped. Sound-mode access is optional.")
    .setPositiveButton("Start setup",(d,w)->{navigate("Permissions");permissionSetup.start();}).setNegativeButton("Later",null).show();},400);
  }
  if(MixerService.prefs(this).getBoolean("enabled",false)&&MixerService.instance==null)startForegroundService(new Intent(this,MixerService.class));
 }
 private void navigate(String page){currentPage=page;render(true);}
 private void render(boolean animate){
  status=null;detail=null;mixer=null;
  getWindow().setStatusBarColor(Ui.bg(this));getWindow().setNavigationBarColor(Ui.bg(this));
  getWindow().getDecorView().setSystemUiVisibility(Ui.light(this)?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
  LinearLayout root=Ui.column(this);root.setBackgroundColor(Ui.bg(this));
  root.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets.consumeSystemWindowInsets();});
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(Ui.dp(this,16),Ui.dp(this,8),Ui.dp(this,16),0);
  if(!currentPage.equals("Home")){Button back=Ui.button(this,"‹",()->navigate("Home"));back.setContentDescription("Back to home");header.addView(back,new LinearLayout.LayoutParams(Ui.dp(this,48),Ui.dp(this,48)));}
  TextView title=Ui.text(this,currentPage.equals("Home")?"Stylish Volume":currentPage,23,Ui.text(this));header.addView(title,new LinearLayout.LayoutParams(0,-2,1));root.addView(header);
  // Master switch stays above the scrolling settings on every page.
  enabled=new Switch(this);enabled.setText("Enable Stylish Volume");enabled.setTextSize(17);enabled.setTextColor(Ui.text(this));enabled.setMinHeight(Ui.dp(this,60));enabled.setPadding(Ui.dp(this,24),0,Ui.dp(this,24),0);
  enabled.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{Ui.accent(this),Ui.muted(this)}));
  root.addView(enabled);enabled.setOnCheckedChangeListener((b,value)->{
   if(syncing)return;
   if(value){pendingEnable=true;if(!PerAppVolume.enabled(this)||hasAccess()){enable();pendingEnable=false;}else{syncing=true;enabled.setChecked(false);syncing=false;requestAccess();}}
   else {pendingEnable=false;MixerService.prefs(this).edit().putBoolean("enabled",false).apply();if(MixerService.instance!=null)MixerService.instance.hide();stopService(new Intent(this,MixerService.class));}
   update();
  });
  ScrollView scroll=new ScrollView(this);content=scroll;scroll.setFillViewport(true);scroll.setClipToPadding(false);
  LinearLayout page=Ui.column(this);int p=Ui.dp(this,24);page.setPadding(p,Ui.dp(this,12),p,Ui.dp(this,28));scroll.addView(page);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  switch(currentPage){
   case "Home":home(page);break;
   case "Permissions":
    page.addView(Ui.text(this,"One-time setup",24,Ui.text(this)));Ui.gap(page,12);
    if(permissionSetup.getParent()!=null)((ViewGroup)permissionSetup.getParent()).removeView(permissionSetup);
    page.addView(permissionSetup);break;
   case "Live mixer":
    page.addView(Ui.text(this,PerAppVolume.enabled(this)?"All playing apps appear automatically, with only the latest recent app kept below. Muted playback still counts as active.":"Per-app volume is off. Enable it in Volume controls to show app sliders.",14,Ui.muted(this)));Ui.gap(page,16);
    mixer=new PanelView(this,false);page.addView(mixer);break;
   case "About":about(page);break;
   case "Diagnostics":page.addView(new DiagnosticsPage(this));break;
   default:page.addView(new SettingsPage(this,currentPage,this::settingsChanged));break;
  }
  setContentView(root);root.requestApplyInsets();if(animate)Motion.enter(page);update();
 }
 private void settingsChanged(){
  Diagnostics.event(this,"settings","Settings updated");
  if(MixerService.instance!=null)MixerService.instance.hide();
  // Rebuild native popups and controls too when the settings theme changes.
  recreate();
 }
 private void home(LinearLayout page){
  LinearLayout state=Ui.cardView(this);status=Ui.text(this,"",17,Ui.accent(this));detail=Ui.text(this,"",13,Ui.muted(this));state.addView(status);Ui.gap(state,8);state.addView(detail);page.addView(state);Ui.gap(page,12);
  page.addView(Ui.button(this,"Open volume panel",()->{
   if(!Settings.canDrawOverlays(this))overlayPermission();
   else if(MixerService.instance==null)toast("Enable Stylish Volume first.");else MixerService.instance.show();
  }));Ui.gap(page,22);
  page.addView(Ui.caption(this,"PERSONALIZE"));Ui.gap(page,10);
  destination(page,"App appearance","System, Light, Dark, Pure Black and Nothing");
  destination(page,"Panel style","Live style previews, wallpaper colors and blur");
  destination(page,"Size and position","Direction, width, height and screen edge");
  destination(page,"Volume controls","Main slider, system controls and active-app position");
  destination(page,"Feedback and motion","Haptics and subtle animations");Ui.gap(page,16);
  page.addView(Ui.caption(this,"TOOLS"));Ui.gap(page,10);
  destination(page,"Live mixer","Adjust detected apps here");
  destination(page,"Diagnostics","Copy or share crash and issue logs");
  destination(page,"Permissions","Review access; granted permissions are locked");
  destination(page,"About","Compatibility, privacy and style references");
 }
 private void destination(LinearLayout page,String title,String subtitle){
  LinearLayout card=Ui.cardView(this);card.setPadding(Ui.dp(this,18),Ui.dp(this,16),Ui.dp(this,18),Ui.dp(this,16));
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.addView(Ui.text(this,title,17,Ui.text(this)),new LinearLayout.LayoutParams(0,-2,1));row.addView(Ui.text(this,"›",23,Ui.accent(this)));card.addView(row);Ui.gap(card,5);card.addView(Ui.text(this,subtitle,12,Ui.muted(this)));
  card.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(Ui.track(this)),Ui.shape(this,Ui.card(this),22),null));
  card.setFocusable(true);card.setClickable(true);card.setContentDescription(title+". "+subtitle);card.setOnClickListener(v->{Haptics.tap(this);navigate(title);});page.addView(card);Ui.gap(page,8);
 }
 private void about(LinearLayout page){
  page.addView(Ui.text(this,"Stylish Volume 0.9.3",25,Ui.text(this)));Ui.gap(page,16);
  page.addView(Ui.text(this,"The app icon supports Android Themed icons on compatible Android 13+ launchers. Enable Themed icons in your home-screen Wallpaper & style settings to use wallpaper colors.",14,Ui.muted(this)));Ui.gap(page,16);
  page.addView(Ui.button(this,"Open-source licenses",()->LicenseNotices.show(this)));Ui.gap(page,16);
  page.addView(Ui.text(this,"Enable once to detect audio apps automatically. No app-by-app setup is needed. App sliders scale audio relative to system media volume. They do not force apps to play together. Apps sharing an Android UID share one level.",14,Ui.muted(this)));Ui.gap(page,16);
  page.addView(Ui.text(this,"Turning off the top switch restores app attenuation and the standard volume buttons. Your settings stay saved. Android 13+ supports shell-started Shizuku; earlier Android builds require root-started Shizuku or Sui. Device compatibility varies.",14,Ui.muted(this)));Ui.gap(page,16);
  page.addView(Ui.text(this,"No ads, accounts, audio recording or network permission. On non-root devices, Shizuku usually needs restarting after a reboot.",14,Ui.muted(this)));Ui.gap(page,20);
  TextView refs=Ui.text(this,"Style references (independent adaptations, not OEM components):\n\nAndroid 11/12/15 (MIT geometry): https://github.com/noel-digital-fan/volume_plus_plus\n\nOne UI: https://github.com/thejaustin/SuperShade\n\nNothing: https://github.com/AgentKosticka/Amply\n\nHyperOS: https://github.com/Houssam-2021/Blur\n\nOxygenOS: https://github.com/DHD2280/Oxygen-Customizer\n\nhttps://github.com/HaSSaN-L/Stylish-Volume",13,Ui.muted(this));
  android.text.util.Linkify.addLinks(refs,android.text.util.Linkify.WEB_URLS);refs.setLinkTextColor(Ui.accent(this));refs.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());page.addView(refs);
 }
 private boolean hasAccess(){try{return Shizuku.pingBinder()&&Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED;}catch(Exception e){return false;}}
 private void requestAccess(){
  if(!Shizuku.pingBinder()){
   new AlertDialog.Builder(this).setTitle("Start Shizuku or Sui").setMessage("Start Shizuku, then return here and connect. Shizuku supports wireless debugging and root. Active Sui is detected automatically.")
    .setPositiveButton("Open Shizuku",(d,w)->{Intent launch=getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");if(launch!=null)startActivity(launch);else startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://shizuku.rikka.app/download/")));})
    .setNegativeButton("Later",(d,w)->{pendingEnable=false;}).show();return;
  }
  try{if(hasAccess()){if(pendingEnable){enable();pendingEnable=false;}else toast("Audio access is already connected.");}else Shizuku.requestPermission(10);}catch(Exception e){Diagnostics.error(this,"Shizuku permission",e);toast("Could not request access: "+e.getMessage());}
 }
 private void overlayPermission(){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}
 private void enable(){
  if(!Settings.canDrawOverlays(this)){navigate("Permissions");permissionSetup.start();toast("Allow the floating panel, then enable Stylish Volume.");return;}
  MixerService.prefs(this).edit().putBoolean("enabled",true).apply();startForegroundService(new Intent(this,MixerService.class));
 }
 private void update(){
  if(enabled==null)return;
  syncing=true;enabled.setChecked(MixerService.prefs(this).getBoolean("enabled",false));syncing=false;
  MixerService service=MixerService.instance;
  if(status!=null)status.setText(!enabled.isChecked()?"Stylish Volume off":service==null?"Starting…":service.status);
  if(detail!=null)detail.setText(service==null?(PerAppVolume.enabled(this)?"Enable once. Any playing app appears automatically.":"Enable the volume panel. Per-app volume is off."):service.detail);
  if(permissionSetup!=null)permissionSetup.refresh();if(mixer!=null)mixer.update();
 }
 private void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
 @Override public void onBackPressed(){if(!currentPage.equals("Home"))navigate("Home");else super.onBackPressed();}
 @Override public void onSaveInstanceState(Bundle out){out.putString("page",currentPage);if(content!=null)out.putInt("scroll_y",content.getScrollY());super.onSaveInstanceState(out);}
 @Override public void onResume(){super.onResume();if(palette!=Ui.palette(this)){recreate();return;}main.removeCallbacks(tick);main.post(tick);if(permissionSetup!=null)permissionSetup.returned();}
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] grants){super.onRequestPermissionsResult(request,permissions,grants);if(permissionSetup!=null)permissionSetup.returned();}
 @Override public void onPause(){main.removeCallbacks(tick);super.onPause();}
 @Override public void onDestroy(){main.removeCallbacksAndMessages(null);Shizuku.removeRequestPermissionResultListener(permission);super.onDestroy();}
}
