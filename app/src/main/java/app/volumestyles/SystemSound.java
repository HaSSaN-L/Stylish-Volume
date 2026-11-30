package app.volumestyles;
import android.content.Context;
import android.media.AudioManager;
import android.os.*;
import android.widget.Toast;
final class SystemSound {
 static String mode(Context c){
  switch(c.getSystemService(AudioManager.class).getRingerMode()){
   case AudioManager.RINGER_MODE_SILENT:return "Silent";
   case AudioManager.RINGER_MODE_VIBRATE:return "Vibrate";
   default:return "Sound";
  }
 }
 static void mode(Context c,int mode){
  if(mode==AudioManager.RINGER_MODE_VIBRATE&&!c.getSystemService(Vibrator.class).hasVibrator()){
   Toast.makeText(c,"This device has no vibrator",Toast.LENGTH_SHORT).show();return;
  }
  try{c.getSystemService(AudioManager.class).setRingerMode(mode);}
  catch(SecurityException e){denied(c);}
 }
 static void cycle(Context c){
  int current=c.getSystemService(AudioManager.class).getRingerMode();
  mode(c,current==AudioManager.RINGER_MODE_NORMAL?AudioManager.RINGER_MODE_VIBRATE:current==AudioManager.RINGER_MODE_VIBRATE?AudioManager.RINGER_MODE_SILENT:AudioManager.RINGER_MODE_NORMAL);
 }
 static int level(Context c,int stream){return c.getSystemService(AudioManager.class).getStreamVolume(stream);}
 static void set(Context c,int stream,int value){
  AudioManager a=c.getSystemService(AudioManager.class);
  int minimum=Build.VERSION.SDK_INT>=28?a.getStreamMinVolume(stream):stream==AudioManager.STREAM_VOICE_CALL?1:0;
  try{a.setStreamVolume(stream,Math.max(minimum,value),0);}
  catch(SecurityException e){denied(c);}
 }
 static void step(Context c,int key){
  AudioManager a=c.getSystemService(AudioManager.class);
  int before=a.getStreamVolume(PanelOptions.effectiveMain(c));
  try{a.adjustStreamVolume(PanelOptions.effectiveMain(c),key==android.view.KeyEvent.KEYCODE_VOLUME_UP?AudioManager.ADJUST_RAISE:AudioManager.ADJUST_LOWER,0);if(before!=a.getStreamVolume(PanelOptions.effectiveMain(c)))Haptics.tick(c,false);}
  catch(SecurityException e){denied(c);}
 }
  private static long lastDenied;
 private static void denied(Context c){
  long now=android.os.SystemClock.elapsedRealtime();
  if(lastDenied==0||now-lastDenied>4000){
   lastDenied=now;Toast.makeText(c,"Android requires Do Not Disturb access. Enable it in Stylish Volume setup.",Toast.LENGTH_LONG).show();
  }
 }
}