package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class FooterAlignmentTest {
 @Test public void verticalArrowCentersUnderTheMainColumn(){assertEquals(36,SliderFooter.left(36,72,276)+36);}
 @Test public void horizontalArrowCentersUnderTheTrack(){assertEquals(138,SliderFooter.left(138,56,276)+28);}
 @Test public void scrolledTrackKeepsTheArrowWithinTheFooter(){assertEquals(0,SliderFooter.left(-20,72,276));assertEquals(204,SliderFooter.left(400,72,276));}
 @Test public void footerDirectionsAreDownAndUpOnBothScreenEdges(){for(boolean left:new boolean[]{true,false}){assertEquals(PanelActionButton.EXPAND,PanelActionButton.arrow(false,false,left));assertEquals(PanelActionButton.COLLAPSE,PanelActionButton.arrow(false,true,left));}}
}
