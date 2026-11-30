package app.volumestyles;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class InteractionTest {
 private static List<String> list(String...v){return Arrays.asList(v);}
 @Test public void outsideEventAlwaysDismisses(){assertTrue(PanelInteraction.outside(4,0,0,64,200));}
 @Test public void downBeyondAnyEdgeDismisses(){assertTrue(PanelInteraction.outside(0,-1,50,64,200));assertTrue(PanelInteraction.outside(0,64,50,64,200));assertTrue(PanelInteraction.outside(0,20,-1,64,200));assertTrue(PanelInteraction.outside(0,20,200,64,200));}
 @Test public void insideTouchesAndOwnedDragAreNotOutsideTaps(){assertFalse(PanelInteraction.outside(0,32,50,64,200));assertFalse(PanelInteraction.outside(2,-20,50,64,200));assertFalse(PanelInteraction.outside(1,-20,50,64,200));}
 @Test public void verticalPaddingCannotChangeVolume(){assertFalse(PanelInteraction.hit(true,64,160,0,80,22,10,4));assertFalse(PanelInteraction.hit(true,64,160,32,0,22,10,4));assertTrue(PanelInteraction.hit(true,64,160,32,80,22,10,4));}
 @Test public void horizontalPaddingCannotChangeVolume(){assertFalse(PanelInteraction.hit(false,220,56,110,0,40,10,4));assertFalse(PanelInteraction.hit(false,220,56,0,28,40,10,4));assertTrue(PanelInteraction.hit(false,220,56,110,28,40,10,4));}
 @Test public void crossAxisSwipeCanScrollWithoutChangingLevel(){assertTrue(PanelInteraction.crossSwipe(true,40,2,8));assertFalse(PanelInteraction.crossSwipe(true,2,40,8));assertTrue(PanelInteraction.crossSwipe(false,2,40,8));}
 @Test public void tapPositionUsesThePaintedEndpoints(){assertEquals(0,PanelInteraction.fraction(false,220,56,10,28,10),0);assertEquals(1,PanelInteraction.fraction(false,220,56,210,28,10),0);assertEquals(1,PanelInteraction.fraction(true,64,160,32,10,10),0);assertEquals(0,PanelInteraction.fraction(true,64,160,32,150,10),0);}
 @Test public void dragOutsideTheTrackClampsSafely(){assertEquals(0,PanelInteraction.fraction(false,220,56,-100,28,10),0);assertEquals(1,PanelInteraction.fraction(false,220,56,1000,28,10),0);}
 @Test public void recentFirstMovesOnlyTheRecentControl(){List<String> original=list("a:active","s:2","a:recent","s:4");assertEquals(list("a:recent","a:active","s:2","s:4"),PanelOrder.recentFirst(original,list("a:active"),true));assertEquals(list("a:active","s:2","a:recent","s:4"),original);}
 @Test public void defaultPositionAndActiveOnlyOrderStayUnchanged(){List<String> order=list("a:one","a:two","s:2");assertEquals(order,PanelOrder.recentFirst(order,list("a:one","a:two"),true));assertEquals(order,PanelOrder.recentFirst(order,list(),false));}
 @Test public void phoneAndVoipModesUseCallWithoutChangingConfiguredMain(){for(int mode:new int[]{2,3,5,6}){assertTrue(CallState.active(mode));assertEquals(0,CallState.main(3,mode));}assertEquals(3,CallState.main(3,0));assertEquals(4,CallState.main(4,0));}
 @Test public void ringingAndScreeningAreNotActiveCalls(){for(int mode:new int[]{-1,0,1,4})assertFalse(CallState.active(mode));assertFalse(CallState.handleKeys(1));assertTrue(CallState.handleKeys(0));assertTrue(CallState.handleKeys(2));}
}
