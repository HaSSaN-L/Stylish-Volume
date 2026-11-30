package app.volumestyles;

import android.media.AudioAttributes;
import android.os.IBinder;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

/** Runs inside the Shizuku/Sui user service, using that process's shell/root identity. */
public final class AudioBridge extends IAudioBridge.Stub {
    private Object audio;
    private Method configurations;
    private final Map<Integer, Object> touched = new HashMap<>();
    private volatile long lastHeartbeat;
    private final ScheduledExecutorService watchdog = Executors.newSingleThreadScheduledExecutor();

    public AudioBridge() {
        watchdog.scheduleWithFixedDelay(() -> {
            synchronized (this) {
                // Restore attenuation if the app crashes, disconnects, or stops renewing its lease.
                if (lastHeartbeat != 0 && System.currentTimeMillis() - lastHeartbeat > 10000) {
                    restore();
                    lastHeartbeat = 0;
                }
            }
        }, 2, 2, TimeUnit.SECONDS);
    }

    private void connect() throws Exception {
        if (audio != null) return;
        Class<?> manager = Class.forName("android.os.ServiceManager");
        IBinder binder = (IBinder) manager.getMethod("getService", String.class).invoke(null, "audio");
        Class<?> stub = Class.forName("android.media.IAudioService$Stub");
        audio = stub.getMethod("asInterface", IBinder.class).invoke(null, binder);
        configurations = Class.forName("android.media.IAudioService").getMethod("getActivePlaybackConfigurations");
    }

    private static Object call(Object object, String name) throws Exception {
        return object.getClass().getMethod(name).invoke(object);
    }

    @Override public synchronized String snapshot(String levelsJson) {
        JSONObject result = new JSONObject();
        long identity = android.os.Binder.clearCallingIdentity();
        try {
            if (android.os.Build.VERSION.SDK_INT < 33 && android.os.Process.myUid() != 0) {
                throw new UnsupportedOperationException("Android 8–12 requires root-started Shizuku or Sui");
            }
            connect();
            JSONObject levels = new JSONObject(levelsJson);
            lastHeartbeat = System.currentTimeMillis();
            List<?> players = (List<?>) configurations.invoke(audio);
            Map<Integer, JSONObject> apps = new TreeMap<>();
            Set<Integer> liveIds = new HashSet<>();
            for (Object player : players) {
                int id = (Integer) call(player, "getPlayerInterfaceId");
                liveIds.add(id);
                int uid = (Integer) call(player, "getClientUid");
                if (uid < 10000 || uid / 100000 != levels.optInt("_user", 0)) continue;
                // isActive() may turn false solely because gain or media volume is zero.
                // Read the transport state so muted STARTED players remain controllable.
                int playbackState = (Integer) call(player, "getPlayerState");
                double savedGain = levels.optDouble(Integer.toString(uid), 1);
                if (playbackState != 2 && playbackState != 3 && !(savedGain == 0 && playbackState >= 1 && playbackState <= 4)) continue;
                AudioAttributes attrs = (AudioAttributes) call(player, "getAudioAttributes");
                int usage = attrs.getUsage();
                // Never change alarms, calls, notifications, or accessibility audio.
                if (usage != AudioAttributes.USAGE_MEDIA && usage != AudioAttributes.USAGE_GAME
                        && usage != AudioAttributes.USAGE_UNKNOWN) continue;
                JSONObject row = apps.get(uid);
                if (row == null) {
                    row = new JSONObject().put("uid", uid).put("players", 0).put("controllable", 0).put("errors", 0).put("playing",false);
                    apps.put(uid, row);
                }
                row.put("players", row.getInt("players") + 1);if(playbackState==2)row.put("playing",true);
                Object proxy = call(player, "getPlayerProxy");
                if (proxy == null) continue;
                float level = (float) Math.max(0, Math.min(1, levels.optDouble(Integer.toString(uid), 1)));
                try {
                    proxy.getClass().getMethod("setVolume", float.class).invoke(proxy, level);
                    touched.put(id, proxy);
                    row.put("controllable", row.getInt("controllable") + 1);
                } catch (Exception error) {
                    Throwable cause=error.getCause()==null?error:error.getCause();row.put("lastError",cause.getClass().getSimpleName()+": "+String.valueOf(cause.getMessage()));
                    row.put("errors", row.getInt("errors") + 1);
                }
            }
            touched.keySet().retainAll(liveIds);
            JSONArray rows = new JSONArray();
            for (JSONObject row : apps.values()) rows.put(row);
            result.put("ok", true).put("apps", rows).put("identity", android.os.Process.myUid() == 0 ? "Root" : "Shizuku");
        } catch (Exception error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            try { result.put("ok", false).put("error", cause.getClass().getSimpleName() + ": " + String.valueOf(cause.getMessage())); }
            catch (JSONException ignored) { }
            audio = null;
        }
        android.os.Binder.restoreCallingIdentity(identity);
        return result.toString();
    }

    @Override public synchronized void restore() {
        long identity = android.os.Binder.clearCallingIdentity();
        for (Object proxy : touched.values()) {
            try { proxy.getClass().getMethod("setVolume", float.class).invoke(proxy, 1f); }
            catch (Exception ignored) { }
        }
        touched.clear();
        android.os.Binder.restoreCallingIdentity(identity);
    }

    @Override public synchronized void destroy() {
        restore();
        watchdog.shutdownNow();
        System.exit(0);
    }
}
