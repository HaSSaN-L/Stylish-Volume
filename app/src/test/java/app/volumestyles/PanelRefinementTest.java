package app.volumestyles;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class PanelRefinementTest {
 private static List<String> list(String...v){return Arrays.asList(v);}
 @Test public void multiplePlayingAppsKeepOnlyOneRecentApp(){
  ActiveAppTracker t=new ActiveAppTracker();List<String> all=list("a:old","a:youtube","a:facebook");
  t.visible(list("a:old"),all);t.visible(list("a:youtube"),all);
  assertEquals(list("a:facebook","a:youtube","a:old"),t.visible(list("a:youtube","a:facebook"),all));
  t.visible(list("a:old","a:youtube","a:facebook"),all);
  assertEquals(3,t.visible(list("a:old","a:youtube"),all).size());
 }
 @Test public void onlyLatestPausedAppSurvivesWhenAudioStops(){
  ActiveAppTracker t=new ActiveAppTracker();List<String> all=list("a:old","a:new");
  t.visible(list("a:old"),all);t.visible(list("a:new"),all);
  assertEquals(list("a:new"),t.visible(list(),all));
 }
 @Test public void recentAppHasNoOneMinuteOrPollingExpiry(){
  ActiveAppTracker t=new ActiveAppTracker();t.visible(list("a:youtube"),list("a:youtube"));
  for(int i=0;i<1000;i++)assertEquals(list("a:youtube"),t.visible(list(),list("a:youtube")));
 }
 @Test public void persistedHistoryRestoresRecentAfterServiceRestart(){
  ActiveAppTracker t=new ActiveAppTracker();t.remember("a:last");t.remember("a:previous");
  assertEquals(list("a:last"),t.visible(list(),list("a:last","a:previous")));
  assertEquals(list("a:new","a:last"),t.visible(list("a:new"),list("a:last","a:previous","a:new")));
 }
 @Test public void replacingRecentNeverDropsPlayingControls(){
  ActiveAppTracker t=new ActiveAppTracker();List<String> all=list("a:one","a:two","a:three");
  t.visible(list("a:one","a:two"),all);t.visible(list("a:three"),all);
  assertEquals(2,t.visible(list("a:three"),all).size());
  assertTrue(t.visible(list("a:three"),all).contains("a:three"));
 }
 @Test public void multiAppGroupingOverridesSystemOrdering(){
  assertEquals(list("a:one","a:two","s:4","s:2","a:recent"),PanelOrder.resolve("s:4,s:2,a:*",list("s:2","s:4","a:one","a:two","a:recent"),list("a:one","a:two")));
 }
 @Test public void blurStrengthHasUsefulContinuousRange(){assertEquals(0,BlurOptions.radius(-20));assertEquals(80,BlurOptions.radius(200));for(int n=0;n<=80;n++)assertEquals(n,BlurOptions.radius(n));}
 @Test public void unavailableBlurIsExplainedWithoutClaimingItWorks(){assertTrue(BlurOptions.status(false,true).contains("disabled"));assertEquals("Blur is off.",BlurOptions.status(true,false));}
 @Test public void edgeCanReachZero(){assertEquals(0,PanelOptions.clampInset(-10));assertEquals(0,PanelOptions.clampInset(0));assertEquals(2,PanelOptions.clampInset(2));assertEquals(64,PanelOptions.clampInset(100));}
 @Test public void compactControlsShareTheSliderColumnAtEverySize(){
  for(int size=0;size<3;size++){int inner=PanelOptions.width(true,false,size)-8;assertTrue(inner>=48);assertTrue(inner<=72);}
  assertEquals(72,PanelOptions.columnWidth(true));
 }
 @Test public void removedStylesAreNotSelectable(){assertEquals(7,Ui.STYLES.length);assertArrayEquals(new int[]{3,4,5,6,7,8,9},Ui.STYLE_IDS);for(String name:Ui.STYLES)assertFalse(Arrays.asList("Midnight","Paper","Aurora").contains(name));}
 @Test public void oneUiOxygenAndHyperOsHaveDistinctGeometry(){
  SliderGeometry one=SliderGeometry.of(3),oxygen=SliderGeometry.of(7),hyper=SliderGeometry.of(9);
  assertTrue(one.thickness<oxygen.thickness);assertTrue(oxygen.thickness<hyper.thickness);assertTrue(one.radius<oxygen.radius);assertTrue(oxygen.radius<hyper.radius);
  assertFalse(one.capsule);assertFalse(oxygen.capsule);assertFalse(hyper.capsule);
 }
 @Test public void flatFillStartsAtZeroWhileAospKeepsItsIconCapsule(){assertEquals(0,SliderGeometry.of(7).fill(180,0),0);assertEquals(90,SliderGeometry.of(7).fill(180,.5f),0);assertEquals(40,SliderGeometry.of(4).fill(180,0),0);assertEquals(110,SliderGeometry.of(4).fill(180,.5f),0);}
 @Test public void android11AndNothingRetainTheirDistinctRenderModes(){assertTrue(SliderGeometry.of(5).line);assertTrue(SliderGeometry.of(8).dots);assertFalse(SliderGeometry.of(4).line);assertTrue(SliderGeometry.of(6).leadingIcon);assertTrue(SliderGeometry.of(6).stick);assertFalse(SliderGeometry.of(4).stick);}
}
