package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class ExpandedBlurTest {
 @Test public void masterOffDisablesBothPanelStates(){for(boolean only:new boolean[]{true,false})for(boolean expanded:new boolean[]{true,false})assertFalse(BlurOptions.enabled(false,only,expanded));}
 @Test public void defaultModeBlursCompactAndExpanded(){assertTrue(BlurOptions.enabled(true,false,false));assertTrue(BlurOptions.enabled(true,false,true));}
 @Test public void expandedOnlyExcludesTheCompactPanel(){assertFalse(BlurOptions.enabled(true,true,false));assertTrue(BlurOptions.enabled(true,true,true));}
 @Test public void collapseRemovesBothBlurAndFallbackSurface(){boolean requested=BlurOptions.enabled(true,true,false);assertEquals(0,BlurOptions.targetRadius(requested,true,40,2));assertEquals(0,BlurOptions.surfaceAlpha(requested,true,40));assertEquals(0,BlurOptions.surfaceAlpha(requested,false,40));assertTrue(BlurOptions.targetRadius(BlurOptions.enabled(true,true,true),true,40,2)>0);}
}
