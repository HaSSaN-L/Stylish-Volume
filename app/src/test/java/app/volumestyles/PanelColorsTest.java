package app.volumestyles;
import org.junit.Test;
import static org.junit.Assert.*;
public class PanelColorsTest {
 @Test public void androidFallbackHasNoFixedHue(){for(int style=4;style<=6;style++)for(boolean light:new boolean[]{true,false}){PanelColors p=new PanelColors(style,false,light,0xFFFF0000,0xFF00FF00,0xFF222222);assertEquals((p.fill>>16)&255,(p.fill>>8)&255);assertEquals((p.fill>>8)&255,p.fill&255);assertEquals((p.track>>16)&255,p.track&255);}}
 @Test public void oneUiUsesTheSameFillRoleAsItsAccent(){for(boolean light:new boolean[]{true,false}){PanelColors p=new PanelColors(3,false,light,0xFF3779F5,0,0);assertEquals(PanelColors.fallbackAccent(3,light),p.fill);assertEquals(PanelColors.fallbackTrack(3,light),p.track);assertEquals(PanelColors.contrast(p.fill),p.icon);}}
 @Test public void midBrightnessAccentUsesOneConsistentIconContrast(){assertEquals(0xFF141C24,PanelColors.contrast(0xFF909090));assertEquals(0xFFFFFFFF,PanelColors.contrast(0xFF555555));}
 @Test public void everyStyleUsesSelectedWallpaperRoles(){for(int style=3;style<=9;style++)for(boolean light:new boolean[]{true,false}){PanelColors p=new PanelColors(style,true,light,0xFF7950AB,0xFF35284A,0xFF18121E);assertEquals(0xFF7950AB,p.fill);assertEquals(0xFF35284A,p.track);}}
 @Test public void changingWallpaperChangesGlassAndFill(){PanelColors a=new PanelColors(9,true,false,0xFFAA5500,0xFF443322,0xFF181818),b=new PanelColors(9,true,false,0xFF3355CC,0xFF223344,0xFF181818);assertNotEquals(a.fill,b.fill);assertNotEquals(a.track,b.track);assertNotEquals(a.glassTop,b.glassTop);assertNotEquals(a.glassBottom,b.glassBottom);}
 @Test public void glassRetainsItsOriginalPaletteWhenDisabled(){PanelColors p=new PanelColors(9,false,false,0,0,0);assertEquals(0xEAF8FCFF,p.fill);assertEquals(0xFF376CC6,p.icon);}
 @Test public void oneUiFallbackRetainsItsLightAndDarkRails(){assertEquals(0xFFD9DADD,new PanelColors(3,false,true,0,0,0).track);assertEquals(0xFF44464B,new PanelColors(3,false,false,0,0,0).track);}
 @Test public void tintBlendingClampsAndPreservesColorChannels(){assertEquals(0xFF000000,PanelColors.blend(0xFF000000,0xFFFFFFFF,-1));assertEquals(0xFFFFFFFF,PanelColors.blend(0xFF000000,0xFFFFFFFF,2));assertEquals(0xFF808080,PanelColors.blend(0xFF000000,0xFFFFFFFF,.5f));assertEquals(0x80335577,PanelColors.alpha(0xFF335577,128));}
 @Test public void iconContrastChangesWithFillBrightness(){assertEquals(0xFFFFFFFF,PanelColors.contrast(0xFF101010));assertEquals(0xFF141C24,PanelColors.contrast(0xFFF0F0F0));}
}
