package app.volumestyles;
import android.content.*;
import android.media.AudioManager;
import android.view.KeyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class VolumePositionsTest {
 @Test public void appGridHasExactlyTheChosenNumberOfDistinctPositions(){VolumePositions.Range r=new VolumePositions.Range(0,100,20);assertEquals(20,r.count);int previous=-1;for(int i=0;i<r.count;i++){int n=r.level(i);assertTrue(n>previous);previous=n;}assertEquals(0,r.level(0));assertEquals(100,r.level(19));}
 @Test public void systemGridDoesNotInventLevels(){assertEquals(16,new VolumePositions.Range(0,15,100).count);assertEquals(5,new VolumePositions.Range(1,5,100).count);}
 @Test public void defaultRetainsAllNativeLevels(){VolumePositions.Range r=new VolumePositions.Range(0,15,0);for(int i=0;i<=15;i++){assertEquals(i,r.level(i));assertEquals(i,r.position(i));}}
 @Test public void gridButtonsMoveMonotonicallyFromOffGridValues(){VolumePositions.Range r=new VolumePositions.Range(0,15,5);assertEquals(8,r.next(7,1));assertEquals(4,r.next(7,-1));assertEquals(11,r.next(8,1));assertEquals(0,r.next(0,-1));assertEquals(15,r.next(15,1));}
 @Test public void fixedStreamsHaveNoDivisionByZero(){VolumePositions.Range r=new VolumePositions.Range(5,5,20);assertEquals(1,r.count);assertEquals(5,r.level(10));assertEquals(0,r.position(5));assertEquals(5,r.next(5,1));}
 @Test public void minimumCallVolumeIsPreserved(){VolumePositions.Range r=new VolumePositions.Range(1,5,3);assertEquals(1,r.level(0));assertEquals(3,r.level(1));assertEquals(5,r.level(2));}
 private Context context(AudioManager a,int mode,int positions,int level,int max){Context c=mock(Context.class);SharedPreferences p=mock(SharedPreferences.class);when(c.getSystemService(AudioManager.class)).thenReturn(a);when(c.getSharedPreferences("volume_styles",0)).thenReturn(p);when(p.getBoolean("custom_slider_positions",false)).thenReturn(positions>0);when(p.getInt("slider_positions",20)).thenReturn(positions);when(a.getMode()).thenReturn(mode);when(a.getStreamVolume(anyInt())).thenReturn(level);when(a.getStreamMaxVolume(anyInt())).thenReturn(max);return c;}
 @Test public void buttonFollowsTheSelectedGrid(){AudioManager a=mock(AudioManager.class);Context c=context(a,0,5,8,15);SystemSound.step(c,KeyEvent.KEYCODE_VOLUME_UP);verify(a).setStreamVolume(AudioManager.STREAM_MUSIC,11,0);}
 @Test public void callButtonsFollowTheCallGrid(){AudioManager a=mock(AudioManager.class);Context c=context(a,2,3,3,5);SystemSound.step(c,KeyEvent.KEYCODE_VOLUME_DOWN);verify(a).setStreamVolume(AudioManager.STREAM_VOICE_CALL,1,0);}
 @Test public void defaultButtonsUseNormalAndroidAdjustment(){AudioManager a=mock(AudioManager.class);Context c=context(a,0,0,8,15);SystemSound.step(c,KeyEvent.KEYCODE_VOLUME_UP);verify(a).adjustStreamVolume(AudioManager.STREAM_MUSIC,AudioManager.ADJUST_RAISE,0);}
}
