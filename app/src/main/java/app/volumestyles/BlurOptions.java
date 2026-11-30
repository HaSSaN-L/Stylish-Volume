package app.volumestyles;
final class BlurOptions {
 static boolean enabled(boolean panel,boolean extended,boolean expanded){return expanded?extended:panel;}
 static boolean control(String key){return key.equals("blur_panel_radius")||key.equals("blur_extended_radius")||key.equals("blur_panel_width")||key.equals("blur_extended_width");}
 static boolean extendedControl(String key){return key.startsWith("blur_extended_");}
 static int radius(int saved){return Math.max(0,Math.min(80,saved));}
 static int targetRadius(boolean requested,boolean supported,int level,float density){return requested&&supported?Math.round(radius(level)*density):0;}
 static int surfaceAlpha(boolean requested,boolean supported,int level){int strength=radius(level);return !requested||strength==0?0:supported?36+Math.round(strength*92f/80):112+Math.round(strength*112f/80);}
 static float interpolate(float from,float to,float progress){return from+(to-from)*Math.max(0,Math.min(1,progress));}
 static String status(boolean supported,boolean requested){
  if(!requested)return "Blur is off.";
  return supported?"Local panel blur is available. Drag the strength control to preview it live. The rest of the screen stays clear.":"Android has paused or disabled blur. Only the panel uses a frosted surface until blur returns; the rest of the screen stays clear. Check battery saving and window blur settings.";
 }
}
