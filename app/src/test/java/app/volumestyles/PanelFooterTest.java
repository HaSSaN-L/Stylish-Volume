package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class PanelFooterTest {
 @Test public void expandPointsInwardOnEitherScreenEdge(){assertEquals(PanelActionButton.EXPAND_RIGHT,PanelActionButton.arrow(true,false,true));assertEquals(PanelActionButton.EXPAND_LEFT,PanelActionButton.arrow(true,false,false));}
 @Test public void collapsePointsOutwardOnEitherScreenEdge(){assertEquals(PanelActionButton.COLLAPSE_LEFT,PanelActionButton.arrow(true,true,true));assertEquals(PanelActionButton.COLLAPSE_RIGHT,PanelActionButton.arrow(true,true,false));}
 @Test public void footerActionStaysOnThePhysicalEdge(){assertEquals(0,PanelFooter.actionLeft(true,320,48));assertEquals(272,PanelFooter.actionLeft(false,320,48));assertEquals(0,PanelFooter.actionLeft(false,40,48));}
 @Test public void statusAndActionShareTheSameVerticalCenter(){assertEquals(24,PanelFooter.centerTop(16,48)+8);assertEquals(24,PanelFooter.centerTop(48,48)+24);assertEquals(0,PanelFooter.centerTop(48,30));}
}
