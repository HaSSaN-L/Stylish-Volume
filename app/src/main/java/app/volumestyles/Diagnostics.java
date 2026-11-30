package app.volumestyles;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.util.*;
import rikka.shizuku.Shizuku;
final class Diagnostics {
 private static DiagnosticStore store;private static boolean installed;
 private static synchronized DiagnosticStore store(Context c)throws IOException{if(store==null){File root=c.getFilesDir();if(root==null)throw new IOException("App files are unavailable");store=new DiagnosticStore(new File(root,"diagnostics"));}return store;}
 static void install(Context c){if(installed)return;installed=true;Context app=c.getApplicationContext();String savedVersion;try{savedVersion=app.getPackageManager().getPackageInfo(app.getPackageName(),0).versionName;}catch(Exception ignored){savedVersion="unknown";}final String crashVersion=savedVersion;Thread.UncaughtExceptionHandler previous=Thread.getDefaultUncaughtExceptionHandler();Thread.setDefaultUncaughtExceptionHandler((thread,error)->{try{store(app).crash(thread.getName()+" / app "+crashVersion,error,System.currentTimeMillis());}catch(Throwable ignored){}finally{if(previous!=null)previous.uncaughtException(thread,error);else{android.os.Process.killProcess(android.os.Process.myPid());System.exit(10);}}});event(app,"app","Process started");}
 static void event(Context c,String area,String message){try{store(c).event(area,message,System.currentTimeMillis());}catch(Exception ignored){}}
 static void error(Context c,String area,Throwable error){event(c,area,DiagnosticStore.stack(error));}
 static boolean pending(Context c){try{return store(c).pending();}catch(Exception ignored){return false;}}
 static void acknowledge(Context c){try{store(c).acknowledge();}catch(Exception ignored){}}
 static String report(Context c)throws Exception{
  StringBuilder header=new StringBuilder("STYLISH VOLUME DIAGNOSTIC REPORT\nGenerated: "+Instant.now()+"\n");
  PackageInfo info=c.getPackageManager().getPackageInfo(c.getPackageName(),0);header.append("App: ").append(info.versionName).append(" (").append(Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode).append(")\nDevice: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append("\nAndroid: ").append(Build.VERSION.RELEASE).append(" / API ").append(Build.VERSION.SDK_INT).append("\nSecurity patch: ").append(Build.VERSION.SECURITY_PATCH).append("\nABI: ").append(Arrays.toString(Build.SUPPORTED_ABIS)).append('\n');
  header.append("Overlay access: ").append(Settings.canDrawOverlays(c)).append("\nVolume-button service: ").append(PermissionSetupView.buttons(c)).append('\n');
  try{header.append("Shizuku running: ").append(Shizuku.pingBinder());if(Shizuku.pingBinder())header.append(" / uid ").append(Shizuku.getUid()).append(" / permission ").append(Shizuku.checkSelfPermission());header.append('\n');}catch(Exception error){header.append("Shizuku state unavailable: ").append(error.getClass().getSimpleName()).append('\n');}
  if(Build.VERSION.SDK_INT>=31)header.append("System window blur: ").append(c.getSystemService(android.view.WindowManager.class).isCrossWindowBlurEnabled()).append('\n');
  header.append("\nSETTINGS (no saved app names or app levels)\n");Map<String,?> values=MixerService.prefs(c).getAll();for(String key:new String[]{"enabled","per_app_volume","style","app_theme","monet","app_monet","vertical_sliders","main_stream","custom_slider_positions","slider_positions","panel_size","vertical_length_dp","panel_left","panel_y","panel_inset","recent_first","blur_panel","blur_extended_panel","blur_panel_width","blur_extended_width","blur_panel_radius","blur_extended_radius","blur_animation","background_blur","blur_expanded_only","blur_radius","expanded_background","haptics_enabled","haptics","animations"})if(values.containsKey(key))header.append(key).append('=').append(values.get(key)).append('\n');
  MixerService service=MixerService.instance;header.append("\nMIXER\n").append(service==null?"Stopped":service.status+"\n"+service.detail+"\nVisible app count: "+service.rows.size()).append('\n');
  if(service!=null){int errors=0,players=0;for(MixerService.AppRow row:service.rows){errors+=row.errors;players+=row.controllable;}header.append("Player control errors: ").append(errors).append("\nControllable players: ").append(players).append('\n');}
  if(Build.VERSION.SDK_INT>=30){header.append("\nANDROID PROCESS EXIT HISTORY\n");try{for(ApplicationExitInfo exit:c.getSystemService(ActivityManager.class).getHistoricalProcessExitReasons(c.getPackageName(),0,3))header.append(Instant.ofEpochMilli(exit.getTimestamp())).append(" reason=").append(exit.getReason()).append(" status=").append(exit.getStatus()).append(" process=").append(exit.getProcessName()).append("\n").append(DiagnosticStore.bounded(exit.getDescription(),1000)).append('\n');}catch(Exception error){header.append("Unavailable: ").append(error.getClass().getSimpleName()).append('\n');}}
  return store(c).report(header.toString());
 }
 static synchronized File sharedFile(Context c,String report)throws IOException{File directory=new File(c.getCacheDir(),"shared-logs");if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("Cannot create report file");File[] old=directory.listFiles(file->DiagnosticStore.shareName(file.getName()));if(old!=null){Arrays.sort(old,Comparator.comparingLong(File::lastModified).reversed());for(int i=4;i<old.length;i++){c.revokeUriPermission(uri(c,old[i]),Intent.FLAG_GRANT_READ_URI_PERMISSION);Files.deleteIfExists(old[i].toPath());}}File file=new File(directory,"stylish-volume-log-"+UUID.randomUUID().toString().replace("-","")+".txt");try(FileOutputStream out=new FileOutputStream(file)){out.write(report.getBytes(StandardCharsets.UTF_8));}return file;}
 static Uri uri(Context c,File file){return new Uri.Builder().scheme("content").authority(c.getPackageName()+".logs").appendPath(file.getName()).build();}
 static synchronized void clear(Context c)throws IOException{store(c).clear();File directory=new File(c.getCacheDir(),"shared-logs");File[] reports=directory.listFiles(file->DiagnosticStore.shareName(file.getName()));if(reports!=null)for(File file:reports){c.revokeUriPermission(uri(c,file),Intent.FLAG_GRANT_READ_URI_PERMISSION);Files.deleteIfExists(file.toPath());}}
}
