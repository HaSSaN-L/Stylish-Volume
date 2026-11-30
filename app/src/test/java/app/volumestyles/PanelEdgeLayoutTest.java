package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class PanelEdgeLayoutTest {
 @Test public void collapsedArrowPointsDownOnEitherEdge(){assertEquals(PanelActionButton.EXPAND,PanelEdgeLayout.arrow(false,true));assertEquals(PanelActionButton.EXPAND,PanelEdgeLayout.arrow(false,false));}
 @Test public void expandedArrowPointsTowardPhysicalScreenEdge(){assertEquals(PanelActionButton.COLLAPSE_LEFT,PanelEdgeLayout.arrow(true,true));assertEquals(PanelActionButton.COLLAPSE_RIGHT,PanelEdgeLayout.arrow(true,false));}
 @Test public void actionStaysAtThePhysicalEdge(){assertEquals(0,PanelEdgeLayout.actionLeft(true,320,48));assertEquals(272,PanelEdgeLayout.actionLeft(false,320,48));assertEquals(0,PanelEdgeLayout.actionLeft(false,40,48));}
 @Test public void actionCentersOnTrackAndClampsInsideShortWindows(){assertEquals(96,PanelEdgeLayout.actionTop(120,48,280));assertEquals(0,PanelEdgeLayout.actionTop(10,48,280));assertEquals(232,PanelEdgeLayout.actionTop(300,48,280));assertEquals(0,PanelEdgeLayout.actionTop(20,48,30));}
}
