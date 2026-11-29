package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class PanelArrangementTest {
 private final List<String> available=Arrays.asList("s:2","s:4","a:com.player");
 @Test public void defaultOrderUsesAvailableControls(){assertEquals(available,PanelOrder.ordered("",available));}
 @Test public void savedAppsCanMoveBeforeSystemControls(){assertEquals(Arrays.asList("a:com.player","s:2","s:4"),PanelOrder.ordered("a:com.player,s:2,s:4",available));}
 @Test public void duplicatedAndMissingControlsDoNotRender(){assertEquals(Arrays.asList("s:4","s:2","a:com.player"),PanelOrder.ordered("s:4,s:4,s:99,bad,s:2",available));}
 @Test public void moveUpChangesOnlyOnePosition(){assertEquals("s:2,a:com.player,s:4",PanelOrder.moved("",available,"a:com.player",-1));}
 @Test public void boundaryMoveDoesNotChangeOrder(){assertEquals("s:2,s:4,a:com.player",PanelOrder.moved("s:2,s:4,a:com.player",available,"s:2",-1));}
 @Test public void hiddenAppPreferenceSurvivesReordering(){assertTrue(PanelOrder.moved("a:com.hidden,s:2,s:4,a:com.player",available,"s:4",-1).contains("a:com.hidden"));}
 @Test public void newlyDetectedAppsAppendAfterSavedControls(){assertEquals(Arrays.asList("s:4","s:2","a:com.player"),PanelOrder.ordered("s:4,s:2",available));}
 @Test public void heightClampsOutsideValidRange(){assertEquals(96,PanelOptions.clampLength(1));assertEquals(320,PanelOptions.clampLength(900));}
 @Test public void customHeightDoesNotSnapToWidthPreset(){assertEquals(213,PanelOptions.clampLength(213));}
 @Test public void hapticToggleOverridesStrength(){assertFalse(Haptics.enabled(false,2));assertTrue(Haptics.enabled(true,2));assertFalse(Haptics.enabled(true,0));}
}