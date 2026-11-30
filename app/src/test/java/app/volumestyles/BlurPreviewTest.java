package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class BlurPreviewTest {
 @Test public void startsWithoutAnyOverride(){BlurPreview p=new BlurPreview();assertFalse(p.requests(false));assertFalse(p.requests(true));assertFalse(p.adjusting);}
 @Test public void compactPreviewDoesNotForceExtendedBlur(){BlurPreview p=new BlurPreview();p.start(false,false);assertTrue(p.requests(false));assertFalse(p.requests(true));}
 @Test public void switchingPreviewSelectsTheRequestedPanel(){BlurPreview p=new BlurPreview();p.start(false,true);p.start(true,true);assertFalse(p.requests(false));assertTrue(p.requests(true));assertTrue(p.adjusting);}
 @Test public void releasingDragKeepsPreviewButRestoresAnimations(){BlurPreview p=new BlurPreview();p.start(true,true);p.start(true,false);assertTrue(p.requests(true));assertFalse(p.adjusting);}
 @Test public void hidingClearsAllPreviewState(){BlurPreview p=new BlurPreview();p.start(true,true);p.clear();assertFalse(p.requests(true));assertFalse(p.requests(false));assertFalse(p.adjusting);}
}
