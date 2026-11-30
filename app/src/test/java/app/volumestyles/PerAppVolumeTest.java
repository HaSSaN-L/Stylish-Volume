package app.volumestyles;
import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class PerAppVolumeTest {
 private Context context(){Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);when(c.getSharedPreferences("volume_styles",0)).thenReturn(p);when(p.getBoolean("per_app_volume",true)).thenReturn(true);return c;}
 @Test public void existingMixingRemainsEnabledUntilUserDisablesIt(){assertTrue(PerAppVolume.enabled(context()));}
 @Test public void savedOffChoiceIsRespected(){Context c=context();when(MixerService.prefs(c).getBoolean("per_app_volume",true)).thenReturn(false);assertFalse(PerAppVolume.enabled(c));}
 @Test public void togglingDoesNotChangeSavedAppLevels(){Context c=context();SharedPreferences p=MixerService.prefs(c);when(p.getBoolean("per_app_volume",true)).thenReturn(false,true);assertFalse(PerAppVolume.enabled(c));assertTrue(PerAppVolume.enabled(c));verify(p,never()).edit();}
}
