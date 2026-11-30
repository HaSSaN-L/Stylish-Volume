package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class ActiveAppTest {
 private static List<String> list(String...v){return Arrays.asList(v);}
 @Test public void facebookUsesTheSameSlotAsYouTube(){
  String saved="s:2,a:*,s:4";
  assertEquals(list("s:2","a:youtube","s:4"),PanelOrder.resolve(saved,list("s:2","s:4","a:youtube"),list("a:youtube")));
  assertEquals(list("s:2","a:facebook","s:4"),PanelOrder.resolve(saved,list("s:2","s:4","a:facebook"),list("a:facebook")));
 }
 @Test public void oldYouTubePositionMigratesWithoutAppSpecificSetup(){
  assertEquals("s:2,a:*,s:4",PanelOrder.withActiveSlot("s:2,a:youtube,s:4,a:facebook"));
  assertEquals(list("s:2","a:facebook","s:4","a:youtube"),PanelOrder.resolve("s:2,a:youtube,s:4",list("s:2","s:4","a:youtube","a:facebook"),list("a:facebook")));
 }
 @Test public void newAppsUseTheDefaultSecondPositionAfterPinnedMain(){
  assertEquals(list("a:any.package","s:2","s:4"),PanelOrder.resolve("",list("s:2","s:4","a:any.package"),list("a:any.package")));
 }
 @Test public void simultaneousAppsExpandOneSlotWithoutDuplicates(){
  assertEquals(list("s:2","a:facebook","a:youtube","s:4"),PanelOrder.resolve("s:2,a:*,s:4",list("s:2","s:4","a:youtube","a:facebook"),list("a:facebook","a:youtube","a:facebook")));
 }
 @Test public void slotDisappearsWhenNoAppsAreAvailable(){
  assertEquals(list("s:2","s:4"),PanelOrder.resolve("s:2,a:*,s:4",list("s:2","s:4"),list("a:gone")));
 }
 @Test public void movingSlotPersistsForAnyFutureApp(){
  String saved=PanelOrder.moved("a:*,s:2,s:4",list("a:*","s:2","s:4"),"a:*",1);
  assertEquals(list("s:2","a:new","s:4"),PanelOrder.resolve(saved,list("s:2","s:4","a:new"),list("a:new")));
 }
 @Test public void pauseKeepsLastAppInItsSlot(){
  ActiveAppTracker tracker=new ActiveAppTracker();
  tracker.update(list("a:youtube"),list("a:youtube"));
  assertEquals(list("a:youtube"),tracker.update(list(),list("a:youtube")));
 }
 @Test public void newlyPlayingAppTakesPriorityAndPausedAppRemainsAvailable(){
  ActiveAppTracker tracker=new ActiveAppTracker();
  tracker.update(list("a:youtube"),list("a:youtube"));
  assertEquals(list("a:facebook"),tracker.update(list("a:facebook"),list("a:youtube","a:facebook")));
  assertEquals(list("a:facebook"),tracker.update(list(),list("a:youtube","a:facebook")));
 }
 @Test public void pausedAppResumingTakesPriorityAmongSimultaneousAudio(){
  ActiveAppTracker tracker=new ActiveAppTracker();List<String> both=list("a:youtube","a:facebook");
  tracker.update(list("a:youtube"),both);tracker.update(list("a:facebook"),both);
  assertEquals(list("a:youtube","a:facebook"),tracker.update(both,both));
 }
 @Test public void lostAppsNeverLeaveAnUnrecoverableSlot(){
  ActiveAppTracker tracker=new ActiveAppTracker();tracker.update(list("a:gone"),list("a:gone"));
  assertEquals(list(),tracker.update(list(),list()));
  assertEquals(list("a:muted"),tracker.update(list(),list("a:muted")));
 }
 @Test public void migrationIsIdempotent(){String value="s:4,a:*,s:2";assertEquals(value,PanelOrder.withActiveSlot(PanelOrder.withActiveSlot(value)));}
}
