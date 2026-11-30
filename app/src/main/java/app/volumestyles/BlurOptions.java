package app.volumestyles;
final class BlurOptions {
 static int radius(int saved){return Math.max(0,Math.min(80,saved));}
 static String status(boolean supported,boolean requested){
  if(!requested)return "Blur is off.";
  return supported?"Blur is available. Drag the strength control to preview it live.":"Android has paused or disabled blur. A soft dim background is used until blur returns. Check battery saving and window blur settings; some video apps also disable it.";
 }
}
