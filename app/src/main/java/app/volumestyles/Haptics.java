package app.volumestyles;
import android.content.Context;
import android.os.*;
import android.provider.Settings;
final class Haptics {
 private static long last;
 static boolean allowed(long now,long previous,boolean boundary){return previous==0||now-previous>=(boundary?90:65);}
 static boolean enabled(boolean toggle,int strength){return toggle&&strength>0;}
 // Saved 1=Light and 2=Strong remain unchanged; the new Medium value is 3.
 static int choice(int saved){return saved==2?2:saved==3?1:0;}
 static int strength(int choice){return choice==1?3:choice==2?2:1;}
 static int amplitude(int strength){return strength==2?125:strength==3?80:45;}
 static int duration(int strength,boolean boundary){return boundary?16:strength==2?12:strength==3?10:7;}
 static void tap(Context c){pulse(c,false);}
 static void tick(Context c,boolean boundary){pulse(c,boundary);}
 private static synchronized void pulse(Context c,boolean boundary){
  int strength=MixerService.prefs(c).getInt("haptics",1);
  if(!enabled(MixerService.prefs(c).getBoolean("haptics_enabled",strength>0),strength)||Settings.System.getInt(c.getContentResolver(),Settings.System.HAPTIC_FEEDBACK_ENABLED,1)==0)return;
  long now=SystemClock.elapsedRealtime();if(!allowed(now,last,boundary))return;
  Vibrator v=c.getSystemService(Vibrator.class);if(v==null||!v.hasVibrator())return;
  last=now;int amplitude=v.hasAmplitudeControl()?amplitude(strength):VibrationEffect.DEFAULT_AMPLITUDE;
  try{v.vibrate(VibrationEffect.createOneShot(duration(strength,boundary),amplitude));}catch(SecurityException ignored){}
 }
}
