package app.volumestyles;
import java.util.*;
/** Stable ordering shared by the editor and panel renderer. */
final class PanelOrder {
 static final String ACTIVE="a:*";
 static String withActiveSlot(String saved){
  List<String> order=parse(saved);
  if(!order.contains(ACTIVE)){
   int index=0;for(int i=0;i<order.size();i++)if(order.get(i).startsWith("a:")){index=i;break;}
   order.add(index,ACTIVE);
  }
  order.removeIf(t->t.startsWith("a:")&&!t.equals(ACTIVE));
  return String.join(",",order);
 }
 static List<String> resolve(String saved,List<String> candidates,List<String> active){
  List<String> slots=new ArrayList<>(candidates);
  List<String> selected=new ArrayList<>();
  for(String token:active)if(candidates.contains(token)&&!selected.contains(token)){selected.add(token);slots.remove(token);}
  // Concurrent audio is grouped immediately after the pinned main control.
  if(selected.size()>1){
   LinkedHashSet<String> result=new LinkedHashSet<>(selected);
   result.addAll(ordered(withActiveSlot(saved),slots));return new ArrayList<>(result);
  }
  slots.add(ACTIVE);
  LinkedHashSet<String> result=new LinkedHashSet<>();
  for(String token:ordered(withActiveSlot(saved),slots)){
   if(token.equals(ACTIVE))result.addAll(selected);else result.add(token);
  }
  return new ArrayList<>(result);
 }
 static List<String> parse(String saved){
  LinkedHashSet<String> unique=new LinkedHashSet<>();
  if(saved!=null)for(String item:saved.split(",")){
   String value=item.trim();
   if(value.matches("s:[0-9]+|a:[A-Za-z0-9_.]+|a:\\*")&&unique.size()<128)unique.add(value);
  }
  return new ArrayList<>(unique);
 }
 static List<String> recentFirst(List<String> order,List<String> active,boolean first){
  List<String> result=new ArrayList<>(order);if(!first)return result;
  for(String token:order)if(token.startsWith("a:")&&!active.contains(token)){result.remove(token);result.add(0,token);break;}
  return result;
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
