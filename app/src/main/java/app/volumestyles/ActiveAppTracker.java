package app.volumestyles;
import java.util.*;
/** Newly started audio gets the shared slot; the last app keeps it while paused. */
final class ActiveAppTracker {
 private Set<String> previous=new HashSet<>();
 private final List<String> recent=new ArrayList<>();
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
}