package app.volumestyles;
/** Input policies kept independent from Android event dispatch. */
final class PanelInteraction {
 static boolean outside(int action,float x,float y,int width,int height){return action==4||(action==0&&width>0&&height>0&&(x<0||y<0||x>=width||y>=height));}
 static boolean hit(boolean vertical,float width,float height,float x,float y,float thickness,float inset,float slop){
  float along=vertical?y:x,cross=vertical?x:y,length=vertical?height:width,center=(vertical?width:height)/2;
  return along>=inset-slop&&along<=length-inset+slop&&Math.abs(cross-center)<=thickness/2+slop;
 }
 static boolean crossSwipe(boolean vertical,float dx,float dy,float slop){float along=Math.abs(vertical?dy:dx),cross=Math.abs(vertical?dx:dy);return cross>slop&&cross>along;}
 static float fraction(boolean vertical,float width,float height,float x,float y,float inset){float length=Math.max(1,(vertical?height:width)-2*inset);return Math.max(0,Math.min(1,vertical?(height-inset-y)/length:(x-inset)/length));}
}
