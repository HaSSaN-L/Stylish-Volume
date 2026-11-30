package app.volumestyles;
import android.os.RemoteException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
public class AppVolumeSessionTest {
 @Test public void disabledBeforeMixingDoesNotContactBridge()throws Exception{AppVolumeSession session=new AppVolumeSession();session.restore();}
 @Test public void disablingRestoresAppliedBridgeOnce()throws Exception{IAudioBridge bridge=mock(IAudioBridge.class);AppVolumeSession session=new AppVolumeSession();session.snapshot(bridge,"saved levels");session.restore();session.restore();verify(bridge).snapshot("saved levels");verify(bridge,times(1)).restore();verifyNoMoreInteractions(bridge);}
 @Test public void reenablingCanApplySavedLevelsAgain()throws Exception{IAudioBridge bridge=mock(IAudioBridge.class);when(bridge.snapshot("saved levels")).thenReturn("response");AppVolumeSession session=new AppVolumeSession();assertEquals("response",session.snapshot(bridge,"saved levels"));session.restore();assertEquals("response",session.snapshot(bridge,"saved levels"));session.restore();verify(bridge,times(2)).snapshot("saved levels");verify(bridge,times(2)).restore();}
 @Test public void partialSnapshotFailureStillAllowsRestoration()throws Exception{IAudioBridge bridge=mock(IAudioBridge.class);when(bridge.snapshot(anyString())).thenThrow(new RemoteException());AppVolumeSession session=new AppVolumeSession();try{session.snapshot(bridge,"levels");fail();}catch(RemoteException expected){}session.restore();verify(bridge).restore();}
 @Test public void restorationFailureCanBeRetried()throws Exception{IAudioBridge bridge=mock(IAudioBridge.class);doThrow(new RemoteException()).doNothing().when(bridge).restore();AppVolumeSession session=new AppVolumeSession();session.snapshot(bridge,"levels");try{session.restore();fail();}catch(RemoteException expected){}session.restore();session.restore();verify(bridge,times(2)).restore();}
}
