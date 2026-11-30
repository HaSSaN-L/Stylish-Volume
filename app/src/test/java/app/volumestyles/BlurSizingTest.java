package app.volumestyles;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class BlurSizingTest {
 @Test public void visibleFacesAllowNarrowerBlurThanLayoutColumns(){assertEquals(13,BlurWidthGeometry.faceInset(64,38));assertEquals(12,BlurWidthGeometry.faceInset(64,40));assertEquals(6,BlurWidthGeometry.faceInset(64,52));assertEquals(0,BlurWidthGeometry.faceInset(32,40));}
 @Test public void actualBordersAndExtraWidthClampToTheWindow(){int left=BlurWidthGeometry.left(13,0,64);assertEquals(13,left);assertEquals(51,BlurWidthGeometry.right(51,0,left,64));assertEquals(9,BlurWidthGeometry.left(13,4,72));assertEquals(0,BlurWidthGeometry.left(-20,4,64));assertEquals(64,BlurWidthGeometry.right(100,4,0,64));}
 private Context context(Map<String,Integer> values){Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);when(c.getSharedPreferences("volume_styles",0)).thenReturn(p);when(p.getInt(anyString(),anyInt())).thenAnswer(i->values.getOrDefault(i.<String>getArgument(0),i.<Integer>getArgument(1)));when(p.getBoolean(anyString(),anyBoolean())).thenAnswer(i->i.<Boolean>getArgument(1));when(p.getBoolean(eq("blur_panel"),anyBoolean())).thenReturn(true);when(p.getBoolean(eq("blur_extended_panel"),anyBoolean())).thenReturn(true);return c;}
 @Test public void oldNegativeAreasStopAtPanelAndIconBorder(){Context c=context(Map.of("blur_panel_area",-12,"blur_extended_area",-24));assertEquals(0,Ui.blurWidth(c,false));assertEquals(0,Ui.blurWidth(c,true));}
 @Test public void newWidthsOverrideOldAreaChoices(){Context c=context(Map.of("blur_panel_area",24,"blur_extended_area",20,"blur_panel_width",4,"blur_extended_width",8));assertEquals(4,Ui.blurWidth(c,false));assertEquals(8,Ui.blurWidth(c,true));}
 @Test public void minimumWidthNeverCutsIntoControls(){for(int content:new int[]{48,64,296,344}){int extra=BlurWidthGeometry.padding(-32,400,content);assertEquals(0,extra);assertEquals(content,content+extra*2);}}
 @Test public void previousStrengthIsPreservedAndWidthDefaultsTight(){Context c=context(Map.of("blur_radius",43));assertEquals(43,Ui.blurRadius(c,false));assertEquals(43,Ui.blurRadius(c,true));assertEquals(0,Ui.blurWidth(c,false));assertEquals(0,Ui.blurWidth(c,true));}
 @Test public void strengthsAreIndependent(){Context c=context(Map.of("blur_panel_radius",8,"blur_extended_radius",64));assertEquals(8,Ui.blurRadius(c,false));assertEquals(64,Ui.blurRadius(c,true));}
 @Test public void changingOneStrengthRetainsTheOtherLegacyDefault(){Context c=context(Map.of("blur_radius",25,"blur_panel_radius",12));assertEquals(12,Ui.blurRadius(c,false));assertEquals(25,Ui.blurRadius(c,true));}
 @Test public void zeroStrengthRemovesOnlyItsOwnExtraWidth(){Context c=context(Map.of("blur_panel_radius",0,"blur_extended_radius",30,"blur_panel_width",20,"blur_extended_width",12));assertEquals(0,Ui.blurWidth(c,false));assertEquals(12,Ui.blurWidth(c,true));}
 @Test public void widthsAreIndependentAndDisabledBlurHasNoExtraSpace(){Context c=context(Map.of("blur_panel_width",4,"blur_extended_width",14));assertEquals(4,Ui.blurWidth(c,false));assertEquals(14,Ui.blurWidth(c,true));when(MixerService.prefs(c).getBoolean(eq("blur_panel"),anyBoolean())).thenReturn(false);assertEquals(0,Ui.blurWidth(c,false));assertEquals(14,Ui.blurWidth(c,true));}
 @Test public void storedWidthsAndStrengthsAreClamped(){Context c=context(Map.of("blur_panel_radius",-50,"blur_extended_radius",500,"blur_panel_width",-20,"blur_extended_width",999));assertEquals(0,Ui.blurRadius(c,false));assertEquals(80,Ui.blurRadius(c,true));assertEquals(0,Ui.savedBlurWidth(c,false));assertEquals(16,Ui.blurWidth(c,true));}
 @Test public void paddingUsesAvailableRoomWithoutShrinkingControls(){assertEquals(20,BlurWidthGeometry.padding(20,360,296));assertEquals(6,BlurWidthGeometry.padding(32,356,344));assertEquals(0,BlurWidthGeometry.padding(32,296,296));}
 @Test public void extraWidthFitsWideAndNarrowViewports(){for(int width:new int[]{800,360,100,1}){int base=Math.min(296,width);int pad=BlurWidthGeometry.padding(32,width,base);assertTrue(base+2*pad<=width);assertTrue(pad>=0);}}
 @Test public void onlySideSurroundDismissesOnTapWithoutStealingDrags(){assertTrue(BlurWidthGeometry.surround(0,4,300,12));assertTrue(BlurWidthGeometry.surround(0,295,300,12));assertFalse(BlurWidthGeometry.surround(0,150,300,12));assertFalse(BlurWidthGeometry.surround(2,4,300,12));assertFalse(BlurWidthGeometry.surround(0,4,300,0));}
}
