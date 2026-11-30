package app.volumestyles;
import java.util.*;
/** Newly started audio gets the shared slot; the last app keeps it while paused. */
final class ActiveAppTracker {
 private Set<String> previous=new HashSet<>();
 private final List<String> recent=new ArrayList<>();
 void remember(String token){if(token!=null&&token.matches("a:[A-Za-z0-9_.]+")&&!recent.contains(token))recent.add(token);}
 List<String> update(List<String> playing,List<String> available){
  Set<String> live=new LinkedHashSet<>(playing);
  for(String token:live)if(!previous.contains(token)){recent.remove(token);recent.add(0,token);}
  recent.removeIf(t->!available.contains(t));
  previous=live;
  List<String> result=new ArrayList<>();
  for(String token:recent)if(live.contains(token))result.add(token);
  if(result.isEmpty()&&!recent.isEmpty())result.add(recent.get(0));
  if(result.isEmpty()&&!available.isEmpty()){result.add(available.get(0));recent.add(available.get(0));}
  return result;
 }
 /** All playing apps plus at most one most-recent non-playing app. */
 List<String> visible(List<String> playing,List<String> available){
  List<String> priority=update(playing,available),result=new ArrayList<>();
  for(String token:priority)if(playing.contains(token))result.add(token);
  for(String token:recent)if(!playing.contains(token)){result.add(token);break;}
  return result;
 }
}
