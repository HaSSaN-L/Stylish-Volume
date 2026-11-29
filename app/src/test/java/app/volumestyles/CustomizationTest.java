package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class CustomizationTest {
 @Test public void positionsReachBothSafeEdges(){assertEquals(24,PanelOptions.offset(800,200,0,24));assertEquals(576,PanelOptions.offset(800,200,100,24));}
 @Test public void outOfRangePositionIsClamped(){assertEquals(24,PanelOptions.offset(800,200,-90,24));assertEquals(576,PanelOptions.offset(800,200,140,24));}
 @Test public void bigPanelDoesNotProduceNegativeOffset(){assertEquals(24,PanelOptions.offset(300,400,50,24));}
 @Test public void expandedWidthFitsSmallPhone(){assertEquals(296,PanelOptions.fitWidth(344,320,12));}
 @Test public void invalidSizeFallsBackToCompact(){assertEquals(PanelOptions.width(true,false,0),PanelOptions.width(true,false,50));}
 @Test public void mainStreamCannotBeHidden(){assertTrue(PanelOptions.include(false,3,3));assertFalse(PanelOptions.include(false,2,3));}
 @Test public void sizePresetsIncreaseWidth(){assertTrue(PanelOptions.width(false,false,0)<PanelOptions.width(false,false,1));assertTrue(PanelOptions.width(false,false,1)<PanelOptions.width(false,false,2));}
 @Test public void sliderHapticsAreRateLimited(){assertFalse(Haptics.allowed(1010,1000,false));assertTrue(Haptics.allowed(1070,1000,false));}
 @Test public void endpointHapticsHaveLongerSpacing(){assertFalse(Haptics.allowed(1070,1000,true));assertTrue(Haptics.allowed(1090,1000,true));}
}