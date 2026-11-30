package app.volumestyles;
import android.content.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class BlurResetTest {
 private SharedPreferences preferences(Map<String,Object> values){SharedPreferences p=mock(SharedPreferences.class);SharedPreferences.Editor e=mock(SharedPreferences.Editor.class);when(p.edit()).thenReturn(e);when(e.remove(anyString())).thenAnswer(i->{values.remove(i.<String>getArgument(0));return e;});when(p.getBoolean(anyString(),anyBoolean())).thenAnswer(i->values.getOrDefault(i.<String>getArgument(0),i.<Boolean>getArgument(1)));when(p.getInt(anyString(),anyInt())).thenAnswer(i->values.getOrDefault(i.<String>getArgument(0),i.<Integer>getArgument(1)));return p;}
 @Test public void resetClearsCurrentAndLegacyBlurChoicesOnly(){Map<String,Object> values=new HashMap<>();for(String key:BlurSettings.KEYS)values.put(key,1);values.put("per_app_volume",false);values.put("level:youtube",15);values.put("style",9);values.put("expanded_background",false);SharedPreferences p=preferences(values);BlurSettings.reset(p);assertEquals(Map.of("per_app_volume",false,"level:youtube",15,"style",9,"expanded_background",false),values);verify(p.edit(),never()).clear();verify(p.edit(),times(1)).apply();}
 @Test public void resetRestoresOffZeroWidthAndDefaultStrength(){Map<String,Object> values=new HashMap<>(Map.of("background_blur",true,"blur_radius",64,"blur_panel",true,"blur_extended_panel",true,"blur_panel_width",16,"blur_extended_width",12,"blur_animation",false));SharedPreferences p=preferences(values);BlurSettings.reset(p);Context c=mock(Context.class);when(c.getSharedPreferences("volume_styles",0)).thenReturn(p);assertFalse(Ui.panelBlur(c));assertFalse(Ui.extendedBlur(c));assertEquals(0,Ui.savedBlurWidth(c,false));assertEquals(0,Ui.savedBlurWidth(c,true));assertEquals(16,Ui.blurRadius(c,false));assertEquals(16,Ui.blurRadius(c,true));assertTrue(p.getBoolean("blur_animation",true));}
 @Test public void repeatedResetKeepsUnrelatedSettings(){Map<String,Object> values=new HashMap<>(Map.of("haptics",1,"panel_left",true));SharedPreferences p=preferences(values);BlurSettings.reset(p);BlurSettings.reset(p);assertEquals(Map.of("haptics",1,"panel_left",true),values);}
}
