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
  catch(SecurityException e){Diagnostics.error(c,"system sound access",e);denied(c);}
 }
 static void cycle(Context c){
  int current=c.getSystemService(AudioManager.class).getRingerMode();
  mode(c,current==AudioManager.RINGER_MODE_NORMAL?AudioManager.RINGER_MODE_VIBRATE:current==AudioManager.RINGER_MODE_VIBRATE?AudioManager.RINGER_MODE_SILENT:AudioManager.RINGER_MODE_NORMAL);
 }
 static int level(Context c,int stream){return c.getSystemService(AudioManager.class).getStreamVolume(stream);}
 static int minimum(AudioManager a,int stream){return Build.VERSION.SDK_INT>=28?a.getStreamMinVolume(stream):stream==AudioManager.STREAM_VOICE_CALL?1:0;}
 static void set(Context c,int stream,int value){
  AudioManager a=c.getSystemService(AudioManager.class);
  int minimum=minimum(a,stream);
  try{a.setStreamVolume(stream,Math.max(minimum,value),0);}
  catch(SecurityException e){Diagnostics.error(c,"system sound access",e);denied(c);}
 }
 static void step(Context c,int key){
  AudioManager a=c.getSystemService(AudioManager.class);
  int stream=PanelOptions.effectiveMain(c),before=a.getStreamVolume(stream);
  int direction=key==android.view.KeyEvent.KEYCODE_VOLUME_UP?1:-1;
  try{int selected=VolumePositions.selected(c);if(selected==0)a.adjustStreamVolume(stream,direction>0?AudioManager.ADJUST_RAISE:AudioManager.ADJUST_LOWER,0);else{VolumePositions.Range range=new VolumePositions.Range(minimum(a,stream),a.getStreamMaxVolume(stream),selected);a.setStreamVolume(stream,range.next(before,direction),0);}if(before!=a.getStreamVolume(stream))Haptics.tick(c,false);}
  catch(SecurityException e){Diagnostics.error(c,"system sound access",e);denied(c);}
 }
  private static long lastDenied;
 private static void denied(Context c){
  long now=android.os.SystemClock.elapsedRealtime();
  if(lastDenied==0||now-lastDenied>4000){
   lastDenied=now;Toast.makeText(c,"Android requires Do Not Disturb access. Enable it in Stylish Volume setup.",Toast.LENGTH_LONG).show();
  }
 }
}
