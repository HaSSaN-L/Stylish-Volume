package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class HapticIntensityTest {
 @Test public void oldStrongAndLightSettingsKeepTheirMeaning(){assertEquals(0,Haptics.choice(1));assertEquals(2,Haptics.choice(2));assertEquals(1,Haptics.strength(0));assertEquals(2,Haptics.strength(2));}
 @Test public void mediumIsBetweenLightAndStrong(){int medium=Haptics.strength(1);assertEquals(1,Haptics.choice(medium));assertTrue(Haptics.amplitude(1)<Haptics.amplitude(medium));assertTrue(Haptics.amplitude(medium)<Haptics.amplitude(2));assertTrue(Haptics.duration(1,false)<Haptics.duration(medium,false));assertTrue(Haptics.duration(medium,false)<Haptics.duration(2,false));}
 @Test public void everyIntensityStillRespectsTheOffToggle(){for(int choice=0;choice<3;choice++)assertFalse(Haptics.enabled(false,Haptics.strength(choice)));}
}
