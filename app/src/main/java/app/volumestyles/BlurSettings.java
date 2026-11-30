package app.volumestyles;
import android.content.SharedPreferences;
final class BlurSettings {
 static final String[] KEYS={"blur_panel","blur_extended_panel","blur_panel_width","blur_extended_width","blur_panel_radius","blur_extended_radius","blur_animation","background_blur","blur_expanded_only","blur_radius","blur_panel_area","blur_extended_area"};
 static void reset(SharedPreferences preferences){SharedPreferences.Editor edit=preferences.edit();for(String key:KEYS)edit.remove(key);edit.apply();}
}
