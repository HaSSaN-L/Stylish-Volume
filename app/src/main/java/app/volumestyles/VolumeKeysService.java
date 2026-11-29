package app.volumestyles;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.media.AudioManager;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import java.util.HashSet;
import java.util.Set;

public final class VolumeKeysService extends AccessibilityService {
    public static boolean connected;
    private final Set<Integer> handled = new HashSet<>();
    @Override protected void onServiceConnected() { connected = true; }
    @Override public void onDestroy() { connected = false; handled.clear(); super.onDestroy(); }
    @Override protected boolean onKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) return false;
        if (event.getAction() == KeyEvent.ACTION_UP) return handled.remove(code);
        MixerService service = MixerService.instance;
        AudioManager audio = getSystemService(AudioManager.class);
        if (service == null || !MixerService.prefs(this).getBoolean("enabled", false)
            || !Settings.canDrawOverlays(this) || audio.getMode() != AudioManager.MODE_NORMAL) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                code == KeyEvent.KEYCODE_VOLUME_UP ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
            startService(new Intent(this, MixerService.class).setAction("SHOW"));
            handled.add(code);
            return true;
        }
        return false;
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }
}