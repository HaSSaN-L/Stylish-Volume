package app.volumestyles;
import android.content.Context;
final class VolumePositions {
 static int selected(Context c){return MixerService.prefs(c).getBoolean("custom_slider_positions",false)?Math.max(2,Math.min(101,MixerService.prefs(c).getInt("slider_positions",20))):0;}
 static final class Range {
  final int min,max,count;
  Range(int min,int max,int requested){this.min=min;this.max=Math.max(min,max);int nativeCount=this.max-min+1;count=requested<=0?nativeCount:Math.min(nativeCount,Math.max(2,Math.min(101,requested)));}
  int level(int position){return count<=1?min:min+Math.round((max-min)*Math.max(0,Math.min(count-1,position))/(float)(count-1));}
  int position(int level){return max==min?0:Math.round((Math.max(min,Math.min(max,level))-min)*(count-1)/(float)(max-min));}
  int next(int value,int direction){int index=position(value),candidate=level(index);if(direction>0&&candidate<=value)index++;else if(direction<0&&candidate>=value)index--;return level(index);}
 }
}
