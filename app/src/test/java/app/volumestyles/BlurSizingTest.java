package app.volumestyles;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class BlurSizingTest {
 @Test public void negativeAreasRemainIndependent(){Context c=context(Map.of("blur_panel_area",-12,"blur_extended_area",-24));assertEquals(-12,Ui.blurArea(c,false));assertEquals(-24,Ui.blurArea(c,true));assertEquals(-32,BlurAreaGeometry.area(-999));}
 @Test public void negativeAreaShrinksOnlyVisualBounds(){assertEquals(12,BlurAreaGeometry.inset(-12,300,200,8));assertEquals(0,BlurAreaGeometry.padding(-12,360,600,296,96));assertEquals(0,BlurAreaGeometry.inset(24,300,200,8));}
 @Test public void shrinkingKeepsSmallWindowsPositive(){assertEquals(28,BlurAreaGeometry.inset(-32,64,200,8));assertEquals(0,BlurAreaGeometry.inset(-32,6,6,8));for(int width:new int[]{1,8,16,64,296}){int inset=BlurAreaGeometry.inset(-32,width,200,8);assertTrue(width-2*inset>0);}}
 private Context context(Map<String,Integer> values){Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);when(c.getSharedPreferences("volume_styles",0)).thenReturn(p);when(p.getInt(anyString(),anyInt())).thenAnswer(i->values.getOrDefault(i.<String>getArgument(0),i.<Integer>getArgument(1)));when(p.getBoolean(anyString(),anyBoolean())).thenAnswer(i->i.<Boolean>getArgument(1));when(p.getBoolean(eq("blur_panel"),anyBoolean())).thenReturn(true);when(p.getBoolean(eq("blur_extended_panel"),anyBoolean())).thenReturn(true);return c;}
 @Test public void previousStrengthIsPreservedAndAreaDefaultsTight(){Context c=context(Map.of("blur_radius",43));assertEquals(43,Ui.blurRadius(c,false));assertEquals(43,Ui.blurRadius(c,true));assertEquals(0,Ui.blurArea(c,false));assertEquals(0,Ui.blurArea(c,true));}
 @Test public void strengthsAreIndependent(){Context c=context(Map.of("blur_panel_radius",8,"blur_extended_radius",64));assertEquals(8,Ui.blurRadius(c,false));assertEquals(64,Ui.blurRadius(c,true));}
 @Test public void changingOneStrengthRetainsTheOtherLegacyDefault(){Context c=context(Map.of("blur_radius",25,"blur_panel_radius",12));assertEquals(12,Ui.blurRadius(c,false));assertEquals(25,Ui.blurRadius(c,true));}
 @Test public void zeroStrengthRemovesOnlyItsOwnSurround(){Context c=context(Map.of("blur_panel_radius",0,"blur_extended_radius",30,"blur_panel_area",20,"blur_extended_area",24));assertEquals(0,Ui.blurArea(c,false));assertEquals(24,Ui.blurArea(c,true));}
 @Test public void areaSizesAreIndependentAndDisabledBlurHasNoExtraSpace(){Context c=context(Map.of("blur_panel_area",4,"blur_extended_area",28));assertEquals(4,Ui.blurArea(c,false));assertEquals(28,Ui.blurArea(c,true));when(MixerService.prefs(c).getBoolean(eq("blur_panel"),anyBoolean())).thenReturn(false);assertEquals(0,Ui.blurArea(c,false));assertEquals(28,Ui.blurArea(c,true));}
 @Test public void storedSizesAndStrengthsAreClamped(){Context c=context(Map.of("blur_panel_radius",-50,"blur_extended_radius",500,"blur_panel_area",-20,"blur_extended_area",999));assertEquals(0,Ui.blurRadius(c,false));assertEquals(80,Ui.blurRadius(c,true));assertEquals(0,Ui.blurArea(c,false));assertEquals(32,Ui.blurArea(c,true));}
 @Test public void paddingUsesAvailableRoomWithoutShrinkingTheControls(){assertEquals(20,BlurAreaGeometry.padding(20,360,600,296,96));assertEquals(6,BlurAreaGeometry.padding(32,356,600,344,96));assertEquals(0,BlurAreaGeometry.padding(32,296,600,296,96));}
 @Test public void paddingStaysInsidePortraitLandscapeAndTinyBounds(){for(int[] bounds:new int[][]{{360,760},{800,280},{100,80}}){int base=Math.min(296,bounds[0]);int pad=BlurAreaGeometry.padding(32,bounds[0],bounds[1],base,96);assertTrue(base+2*pad<=bounds[0]);assertTrue(pad>=0);assertTrue(2*pad<=bounds[1]);}assertEquals(2,BlurAreaGeometry.padding(32,360,100,296,96));}
 @Test public void surroundingBlurDismissesOnTapWithoutStealingSliderDrags(){assertTrue(BlurAreaGeometry.surround(0,4,50,300,200,12));assertTrue(BlurAreaGeometry.surround(0,150,195,300,200,12));assertFalse(BlurAreaGeometry.surround(0,50,50,300,200,12));assertFalse(BlurAreaGeometry.surround(2,4,50,300,200,12));assertFalse(BlurAreaGeometry.surround(0,4,50,300,200,0));}
}
