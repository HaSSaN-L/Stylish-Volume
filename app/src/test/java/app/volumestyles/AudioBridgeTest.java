package app.volumestyles;
import android.media.AudioAttributes;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import org.json.*;
import org.junit.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class AudioBridgeTest {
 AudioBridge bridge;FakeAudio audio;
 public static class FakeAudio{
  final List<FakePlayer> players=new ArrayList<>();
  public List<FakePlayer> getActivePlaybackConfigurations(){return players;}
 }
 public static class FakeProxy{float gain=1;int writes;public void setVolume(float v){gain=v;writes++;}}
 public static class FakePlayer{
  int uid=10001,state=2,id=42;boolean externallyMuted;
  final FakeProxy proxy=new FakeProxy();final AudioAttributes attrs=mock(AudioAttributes.class);
  FakePlayer(){when(attrs.getUsage()).thenReturn(AudioAttributes.USAGE_MEDIA);}
  public int getClientUid(){return uid;}public int getPlayerInterfaceId(){return id;}public int getPlayerState(){return state;}
  public boolean isActive(){return state==2&&proxy.gain>0&&!externallyMuted;}
  public AudioAttributes getAudioAttributes(){return attrs;}public FakeProxy getPlayerProxy(){return proxy;}
 }
 void field(String n,Object v)throws Exception{Field f=AudioBridge.class.getDeclaredField(n);f.setAccessible(true);f.set(bridge,v);}
 @Before public void setup()throws Exception{bridge=new AudioBridge();audio=new FakeAudio();field("audio",audio);field("configurations",FakeAudio.class.getMethod("getActivePlaybackConfigurations"));}
 @After public void close()throws Exception{bridge.restore();Field f=AudioBridge.class.getDeclaredField("watchdog");f.setAccessible(true);((ScheduledExecutorService)f.get(bridge)).shutdownNow();}
 JSONArray snapshot(String levels)throws Exception{JSONObject r=new JSONObject(bridge.snapshot(levels));assertTrue(r.toString(),r.getBoolean("ok"));return r.getJSONArray("apps");}
 @Test public void zeroGainKeepsPlayerVisibleAndCanUnmute()throws Exception{
  FakePlayer p=new FakePlayer();audio.players.add(p);assertEquals(1,snapshot("{\"10001\":0}").length());assertFalse(p.isActive());
  assertEquals(1,snapshot("{\"10001\":0}").length());assertEquals(1,snapshot("{\"10001\":0.55}").length());assertEquals(.55f,p.proxy.gain,.001f);
 }
 @Test public void systemMediaMuteDoesNotHideStartedPlayer()throws Exception{FakePlayer p=new FakePlayer();p.externallyMuted=true;audio.players.add(p);assertFalse(p.isActive());assertEquals(1,snapshot("{}").length());}
 @Test public void pausedMutedPlayerRetainsRecoveryControl()throws Exception{FakePlayer p=new FakePlayer();p.state=3;audio.players.add(p);assertEquals(1,snapshot("{\"10001\":0}").length());}
 @Test public void releasedPlayerNotControlled()throws Exception{FakePlayer p=new FakePlayer();p.state=0;audio.players.add(p);assertEquals(0,snapshot("{\"10001\":0}").length());assertEquals(0,p.proxy.writes);}
 @Test public void otherProfileExcluded()throws Exception{FakePlayer p=new FakePlayer();p.uid=1010001;audio.players.add(p);assertEquals(0,snapshot("{\"_user\":0}").length());assertEquals(0,p.proxy.writes);}
 @Test public void independentGainsAndReset()throws Exception{
  FakePlayer a=new FakePlayer(),b=new FakePlayer();b.uid=10002;b.id=43;audio.players.add(a);audio.players.add(b);
  assertEquals(2,snapshot("{\"10001\":0,\"10002\":0.7}").length());assertEquals(0,a.proxy.gain,0);assertEquals(.7f,b.proxy.gain,.001f);
  bridge.restore();assertEquals(1,a.proxy.gain,0);assertEquals(1,b.proxy.gain,0);
 }
 @Test public void pausedPlayerWithNonzeroGainStaysControllable()throws Exception{
  FakePlayer p=new FakePlayer();p.state=3;audio.players.add(p);
  assertFalse(p.isActive());assertEquals(1,snapshot("{\"10001\":0.6}").length());assertEquals(.6f,p.proxy.gain,.001f);
 }
 @Test public void startedMutedPlayerStillCountsAsPlaying()throws Exception{
  FakePlayer p=new FakePlayer();p.externallyMuted=true;audio.players.add(p);
  assertTrue(snapshot("{\"10001\":0}").getJSONObject(0).getBoolean("playing"));
 }
 @Test public void pausedPlayerIsNotMarkedAsPlaying()throws Exception{
  FakePlayer p=new FakePlayer();p.state=3;audio.players.add(p);
  assertFalse(snapshot("{}").getJSONObject(0).getBoolean("playing"));
 }
 @Test public void anyStartedPlayerMakesSharedAppActive()throws Exception{
  FakePlayer paused=new FakePlayer(),started=new FakePlayer();paused.state=3;started.id=43;
  audio.players.add(started);audio.players.add(paused);
  JSONObject row=snapshot("{}").getJSONObject(0);assertEquals(2,row.getInt("players"));assertTrue(row.getBoolean("playing"));
 }
}
