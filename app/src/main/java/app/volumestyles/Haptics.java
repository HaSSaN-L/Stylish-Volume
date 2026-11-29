package app.volumestyles;
import android.content.Context;
import android.os.*;
import android.provider.Settings;
final class Haptics {
 private static long last;
 static boolean allowed(long now,long previous,boolean boundary){return previous==0||now-previous>=(boundary?90:65);}
 static boolean enabled(boolean toggle,int strength){return toggle&&strength>0;}
 static void tap(Context c){pulse(c,false);}
 static void tick(Context c,boolean boundary){pulse(c,boundary);}
 private static synchronized void pulse(Context c,boolean boundary){
  int strength=MixerService.prefs(c).getInt("haptics",1);
  if(!enabled(MixerService.prefs(c).getBoolean("haptics_enabled",strength>0),strength)||Settings.System.getInt(c.getContentResolver(),Settings.System.HAPTIC_FEEDBACK_ENABLED,1)==0)return;
  long now=SystemClock.elapsedRealtime();if(!allowed(now,last,boundary))return;
  Vibrator v=c.getSystemService(Vibrator.class);if(v==null||!v.hasVibrator())return;
  last=now;int amplitude=v.hasAmplitudeControl()?(strength==2?125:45):VibrationEffect.DEFAULT_AMPLITUDE;
  try{v.vibrate(VibrationEffect.createOneShot(boundary?16:strength==2?12:7,amplitude));}catch(SecurityException ignored){}
 }
}