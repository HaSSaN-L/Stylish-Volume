package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class PanelBehaviorTest {
 @Test public void pausedOrReleasedAppsStayAfterNativeListEmpties(){
  RecentApps<Integer> recent=new RecentApps<>();
  recent.merge(Arrays.asList(10001),x->x,x->x);
  assertEquals(Arrays.asList(10001),recent.merge(Collections.emptyList(),x->x,x->x));
 }
 @Test public void resumedAppsDoNotDuplicate(){
  RecentApps<Integer> recent=new RecentApps<>();
  recent.merge(Arrays.asList(10001),x->x,x->x);
  recent.merge(Collections.emptyList(),x->x,x->x);
  assertEquals(Arrays.asList(10001),recent.merge(Arrays.asList(10001),x->x,x->x));
 }
 @Test public void sessionHistoryIsBounded(){
  RecentApps<Integer> recent=new RecentApps<>();
  List<Integer> result=Collections.emptyList();
  for(int i=0;i<30;i++)result=recent.merge(Arrays.asList(i),x->x,x->x);
  assertEquals(24,result.size());assertFalse(result.contains(0));assertTrue(result.contains(29));
 }
 @Test public void compactPanelHasNarrowVerticalWidth(){assertEquals(104,PanelOptions.width(true,false));}
 @Test public void horizontalPanelStartsCompact(){assertEquals(248,PanelOptions.width(false,false));}
 @Test public void expandedPanelHasRoomForControls(){assertEquals(296,PanelOptions.width(true,true));assertEquals(296,PanelOptions.width(false,true));}
 @Test public void invalidMainStreamFallsBackToMedia(){assertEquals(PanelOptions.STREAMS[0],PanelOptions.streamAt(-1));assertEquals(PanelOptions.STREAMS[0],PanelOptions.streamAt(99));}
}