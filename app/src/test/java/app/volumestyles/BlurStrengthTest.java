package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class BlurStrengthTest {
 @Test public void eachStrengthStepChangesTheNativeRadius(){for(int level=1;level<=80;level++)assertTrue(BlurOptions.targetRadius(true,true,level,1)>BlurOptions.targetRadius(true,true,level-1,1));}
 @Test public void strengthChangesVisibleFrostOnSupportedAndSuspendedDevices(){for(boolean supported:new boolean[]{true,false})for(int level=1;level<=80;level++)assertTrue(BlurOptions.surfaceAlpha(true,supported,level)>BlurOptions.surfaceAlpha(true,supported,level-1));}
 @Test public void tintOpacityStaysBoundedAndOffIsTransparent(){for(boolean supported:new boolean[]{true,false}){assertEquals(0,BlurOptions.surfaceAlpha(true,supported,0));assertEquals(0,BlurOptions.surfaceAlpha(false,supported,80));assertTrue(BlurOptions.surfaceAlpha(true,supported,999)<=255);assertEquals(BlurOptions.surfaceAlpha(true,supported,80),BlurOptions.surfaceAlpha(true,supported,999));}}
}
