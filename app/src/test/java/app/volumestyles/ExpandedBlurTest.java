package app.volumestyles;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class ExpandedBlurTest {
 private Context context(Map<String,Boolean> values){Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);when(c.getSharedPreferences("volume_styles",0)).thenReturn(p);when(p.getBoolean(anyString(),anyBoolean())).thenAnswer(i->{Boolean value=values.get(i.<String>getArgument(0));return value!=null?value:i.<Boolean>getArgument(1);});return c;}
 @Test public void bothOffKeepsBothStatesClear(){assertFalse(BlurOptions.enabled(false,false,false));assertFalse(BlurOptions.enabled(false,false,true));}
 @Test public void bothOnBlursBothStates(){assertTrue(BlurOptions.enabled(true,true,false));assertTrue(BlurOptions.enabled(true,true,true));}
 @Test public void panelSwitchDoesNotRequireExtendedSwitch(){assertTrue(BlurOptions.enabled(true,false,false));assertFalse(BlurOptions.enabled(true,false,true));}
 @Test public void extendedSwitchDoesNotRequirePanelSwitch(){assertFalse(BlurOptions.enabled(false,true,false));assertTrue(BlurOptions.enabled(false,true,true));}
 @Test public void disabledStateRemovesBlurAndFallback(){for(boolean expanded:new boolean[]{false,true}){boolean requested=BlurOptions.enabled(expanded,!expanded,expanded);assertEquals(0,BlurOptions.targetRadius(requested,true,40,2));assertEquals(0,BlurOptions.surfaceAlpha(requested,true,40));assertEquals(0,BlurOptions.surfaceAlpha(requested,false,40));}}
 @Test public void previousBothStatesSettingIsPreserved(){Context c=context(Map.of("background_blur",true,"blur_expanded_only",false));assertTrue(Ui.blurRequested(c,false));assertTrue(Ui.blurRequested(c,true));}
 @Test public void previousExpandedOnlySettingIsPreserved(){Context c=context(Map.of("background_blur",true,"blur_expanded_only",true));assertFalse(Ui.blurRequested(c,false));assertTrue(Ui.blurRequested(c,true));}
 @Test public void previousDisabledSettingStaysOff(){Context c=context(Map.of("background_blur",false,"blur_expanded_only",true));assertFalse(Ui.blurRequested(c,false));assertFalse(Ui.blurRequested(c,true));}
 @Test public void independentChoicesOverrideLegacySettings(){for(boolean panel:new boolean[]{false,true})for(boolean extended:new boolean[]{false,true}){Context c=context(Map.of("background_blur",true,"blur_expanded_only",true,"blur_panel",panel,"blur_extended_panel",extended));assertEquals(panel,Ui.blurRequested(c,false));assertEquals(extended,Ui.blurRequested(c,true));}}
 @Test public void changingOneSwitchPreservesTheOther(){Map<String,Boolean> values=new HashMap<>();values.put("background_blur",true);values.put("blur_expanded_only",true);Context c=context(values);values.put("blur_panel",true);assertTrue(Ui.blurRequested(c,false));assertTrue(Ui.blurRequested(c,true));values.put("blur_extended_panel",false);assertTrue(Ui.blurRequested(c,false));assertFalse(Ui.blurRequested(c,true));values.put("blur_panel",false);assertFalse(Ui.blurRequested(c,false));assertFalse(Ui.blurRequested(c,true));}
}
