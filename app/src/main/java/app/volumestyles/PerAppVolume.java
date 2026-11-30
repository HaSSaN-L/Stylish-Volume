package app.volumestyles;
import android.content.Context;
final class PerAppVolume {
 static boolean enabled(Context c){return MixerService.prefs(c).getBoolean("per_app_volume",true);}
}
