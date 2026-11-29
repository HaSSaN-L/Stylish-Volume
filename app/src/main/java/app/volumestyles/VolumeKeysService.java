package app.volumestyles;
import android.accessibilityservice.AccessibilityService;
import android.media.AudioManager;
import android.os.*;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import java.util.*;
public final class VolumeKeysService extends AccessibilityService {
 public static boolean connected;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Set<Integer> handled=new HashSet<>();
 private int heldKey;
 private final Runnable repeat=new Runnable(){public void run(){if(heldKey==0||!canHandle()){stopRepeat();return;}step(heldKey);handler.postDelayed(this,75);}};
 @Override protected void onServiceConnected(){connected=true;}
 private boolean canHandle(){return MixerService.instance!=null&&MixerService.prefs(this).getBoolean("enabled",false)&&Settings.canDrawOverlays(this)&&getSystemService(AudioManager.class).getMode()==AudioManager.MODE_NORMAL&&getSystemService(PowerManager.class).isInteractive();}
 private void step(int key){getSystemService(AudioManager.class).adjustStreamVolume(AudioManager.STREAM_MUSIC,key==KeyEvent.KEYCODE_VOLUME_UP?AudioManager.ADJUST_RAISE:AudioManager.ADJUST_LOWER,0);if(MixerService.instance!=null)MixerService.instance.show();}
 private void stopRepeat(){handler.removeCallbacks(repeat);heldKey=0;}
 @Override protected boolean onKeyEvent(KeyEvent e){
  int key=e.getKeyCode();if(key!=KeyEvent.KEYCODE_VOLUME_UP&&key!=KeyEvent.KEYCODE_VOLUME_DOWN)return false;
  if(e.getAction()==KeyEvent.ACTION_UP){if(heldKey==key)stopRepeat();return handled.remove(key);}
  if(e.getAction()!=KeyEvent.ACTION_DOWN)return false;
  if(!canHandle()){stopRepeat();return false;}
  if(heldKey!=key){stopRepeat();heldKey=key;handled.add(key);step(key);handler.postDelayed(repeat,350);}
  return true;
 }
 @Override public void onInterrupt(){stopRepeat();handled.clear();}
 @Override public void onDestroy(){connected=false;stopRepeat();handled.clear();super.onDestroy();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
}