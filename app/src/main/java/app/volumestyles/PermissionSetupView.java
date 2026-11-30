package app.volumestyles;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.util.*;
import java.util.function.BooleanSupplier;
import rikka.shizuku.Shizuku;
final class PermissionSetupView extends LinearLayout {
 private final Activity a;private final List<Item> items=new ArrayList<>();private boolean guided,waiting;private int next;
 private static class Item{String name,why;BooleanSupplier granted;Runnable action;Button button;}
 PermissionSetupView(Activity a,Runnable shizuku){
  super(a);this.a=a;setOrientation(VERTICAL);int p=Ui.dp(a,18);setPadding(p,p,p,p);setBackground(Ui.shape(a,Ui.card(a),24));
  addView(Ui.text(a,"Permissions and setup",19,Ui.text(a)));Ui.gap(this,8);
  addView(Ui.text(a,"Granted permissions are locked here. Android settings remain available if you need to revoke access.",12,Ui.muted(a)));Ui.gap(this,12);
  add("Notifications","Shows the running-mixer notification.",()->Build.VERSION.SDK_INT<33||a.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED,()->{if(Build.VERSION.SDK_INT>=33)a.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},20);});
  add("Shizuku / Sui audio access (per-app volume)","Only needed when Per-app volume is enabled. Start Shizuku or Sui before connecting.",()->{try{return Shizuku.pingBinder()&&Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED;}catch(Exception e){return false;}},shizuku);
  add("Display over other apps","Shows your chosen volume panel over other apps.",()->Settings.canDrawOverlays(a),()->a.startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+a.getPackageName()))));
  add("Volume buttons","Enable Stylish Volume buttons in Accessibility. It handles volume keys without reading screen contents. For a sideloaded app Android may first require App info > Allow restricted settings.",()->buttons(a),()->a.startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
  add("Sound mode access (optional)","Some devices require Do Not Disturb access for Sound / Vibrate / Silent changes.",()->a.getSystemService(NotificationManager.class).isNotificationPolicyAccessGranted(),()->a.startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
  addView(Ui.button(a,"Continue guided setup",this::start));refresh();
 }
 static boolean buttons(Context c){
  AccessibilityManager manager=c.getSystemService(AccessibilityManager.class);
  for(android.accessibilityservice.AccessibilityServiceInfo info:manager.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)){
   android.content.pm.ServiceInfo s=info.getResolveInfo().serviceInfo;
   if(c.getPackageName().equals(s.packageName)&&VolumeKeysService.class.getName().equals(s.name))return true;
  }return false;
 }
 private void add(String name,String why,BooleanSupplier granted,Runnable action){
  Item item=new Item();item.name=name;item.why=why;item.granted=granted;item.action=action;
  addView(Ui.text(a,name,15,Ui.text(a)));addView(Ui.text(a,why,12,Ui.muted(a)));
  item.button=Ui.button(a,"Grant",()->{if(!item.granted.getAsBoolean())item.action.run();});addView(item.button);Ui.gap(this,10);items.add(item);
 }
 void refresh(){for(Item i:items){boolean yes=i.granted.getAsBoolean();i.button.setEnabled(!yes);i.button.setAlpha(yes?.55f:1);i.button.setText(yes?"Granted":i.name.startsWith("Shizuku")?"Connect":"Grant access");}}
 void start(){guided=true;waiting=false;next=0;advance();}
 void returned(){refresh();if(guided&&waiting){waiting=false;postDelayed(this::advance,450);}}
 private void advance(){
  if(!guided)return;while(next<items.size()&&(items.get(next).granted.getAsBoolean()||items.get(next).name.startsWith("Shizuku")&&!PerAppVolume.enabled(a)))next++;
  if(next>=items.size()){guided=false;Toast.makeText(a,"Setup review complete",Toast.LENGTH_SHORT).show();return;}
  Item i=items.get(next++);new AlertDialog.Builder(a).setTitle(i.name).setMessage(i.why)
   .setPositiveButton("Enable",(d,w)->{waiting=true;try{i.action.run();}catch(Exception e){waiting=false;Toast.makeText(a,"Open Android settings to finish this permission",Toast.LENGTH_LONG).show();advance();}})
   .setNegativeButton("Skip",(d,w)->advance()).setOnCancelListener(d->{guided=false;waiting=false;}).show();
 }
}
