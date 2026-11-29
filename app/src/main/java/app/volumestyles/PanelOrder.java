package app.volumestyles;
import java.util.*;
/** Stable ordering shared by the editor and panel renderer. */
final class PanelOrder {
 static List<String> parse(String saved){
  LinkedHashSet<String> unique=new LinkedHashSet<>();
  if(saved!=null)for(String item:saved.split(",")){
   String value=item.trim();
   if(value.matches("s:[0-9]+|a:[A-Za-z0-9_.]+")&&unique.size()<128)unique.add(value);
  }
  return new ArrayList<>(unique);
 }
 static List<String> ordered(String saved,List<String> candidates){
  LinkedHashSet<String> remaining=new LinkedHashSet<>(candidates);List<String> result=new ArrayList<>();
  for(String token:parse(saved))if(remaining.remove(token))result.add(token);
  result.addAll(remaining);return result;
 }
 static String moved(String saved,List<String> candidates,String token,int direction){
  List<String> visible=ordered(saved,candidates);int from=visible.indexOf(token),to=from+direction;
  if(from<0||to<0||to>=visible.size())return saved==null?"":saved;
  Collections.swap(visible,from,to);
  for(String hidden:parse(saved))if(!visible.contains(hidden))visible.add(hidden);
  return String.join(",",visible);
 }
}