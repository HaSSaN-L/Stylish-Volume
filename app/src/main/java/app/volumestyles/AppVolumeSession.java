package app.volumestyles;
import android.os.RemoteException;
/** Owns the bridge whose player gains must be restored when optional mixing stops. */
final class AppVolumeSession {
 private IAudioBridge applied;
 String snapshot(IAudioBridge bridge,String levels)throws RemoteException{applied=bridge;return bridge.snapshot(levels);}
 void restore()throws RemoteException{if(applied!=null){applied.restore();applied=null;}}
}
