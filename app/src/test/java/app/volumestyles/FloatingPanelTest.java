package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class FloatingPanelTest {
 @Test public void asymmetricGlyphIsCenteredUsingItsWholeBounds(){float offset=ButtonFrame.centerOffset(-9,14);assertEquals(0,(-9+offset+14+offset)/2,0);}
 @Test public void materialViewportKeepsItsCenter(){assertEquals(-12,ButtonFrame.centerOffset(3,21),0);}
 @Test public void labeledFaceAndRippleUseTheSameCenter(){assertEquals(23,ButtonFrame.centerY(65,true,1),0);assertEquals(60.375f,ButtonFrame.centerY(170.625f,true,2.625f),.001f);}
 @Test public void compactFaceCentersAcrossWholeButton(){assertEquals(24,ButtonFrame.centerY(48,false,1),0);assertEquals(31.5f,ButtonFrame.centerY(63,false,1.3125f),0);}
 @Test public void everyFaceHasPaddingAroundA24UnitGlyph(){for(int style:Ui.STYLE_IDS){ButtonFrame f=ButtonFrame.of(style);assertTrue(f.width>=32);assertTrue(f.height>=32);}}
 @Test public void rightEdgeArrowsExpandInwardAndCollapseOutward(){assertEquals(PanelActionButton.EXPAND_LEFT,PanelActionButton.arrow(true,false,false));assertEquals(PanelActionButton.COLLAPSE_RIGHT,PanelActionButton.arrow(true,true,false));}
 @Test public void leftEdgeArrowsReverseWithPhysicalEdge(){assertEquals(PanelActionButton.EXPAND_RIGHT,PanelActionButton.arrow(true,false,true));assertEquals(PanelActionButton.COLLAPSE_LEFT,PanelActionButton.arrow(true,true,true));}
 @Test public void horizontalArrowsFollowVerticalExpansion(){assertEquals(PanelActionButton.EXPAND,PanelActionButton.arrow(false,false,true));assertEquals(PanelActionButton.COLLAPSE,PanelActionButton.arrow(false,true,false));}
 @Test public void sideControlAlignsToTheActualTrack(){int y=SliderSideLayout.sideTop(26,112,48,190);assertEquals(26+112/2,y+48/2);assertEquals(0,SliderSideLayout.sideTop(-20,20,48,100));assertEquals(52,SliderSideLayout.sideTop(120,112,48,100));}
 @Test public void optionalBlurOffClearsRadiusAndSurface(){assertEquals(0,BlurOptions.targetRadius(false,true,80,3));assertEquals(0,BlurOptions.surfaceAlpha(false,true,80));assertEquals(0,BlurOptions.surfaceAlpha(true,true,0));}
 @Test public void suspendedBlurUsesOnlyLocalFrost(){assertEquals(0,BlurOptions.targetRadius(true,false,80,3));assertTrue(BlurOptions.surfaceAlpha(true,false,80)>BlurOptions.surfaceAlpha(true,true,80));assertTrue(BlurOptions.status(false,true).contains("rest of the screen stays clear"));}
 @Test public void blurSupportsFractionalDisplayDensity(){assertEquals(42,BlurOptions.targetRadius(true,true,16,2.625f));}
 @Test public void blurInterpolationClampsAndCanReverseSmoothly(){assertEquals(10,BlurOptions.interpolate(10,40,-1),0);assertEquals(25,BlurOptions.interpolate(10,40,.5f),0);assertEquals(40,BlurOptions.interpolate(10,40,2),0);assertEquals(20,BlurOptions.interpolate(40,0,.5f),0);}
}
