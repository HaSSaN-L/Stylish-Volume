package app.volumestyles;
import java.util.*;
import java.util.function.*;
/** A bounded session roster: native players can disappear on pause or release. */
final class RecentApps<T> {
 private final LinkedHashMap<Integer,T> known=new LinkedHashMap<>();
 List<T> merge(List<T> current,ToIntFunction<T> uid,UnaryOperator<T> retained){
  Set<Integer> active=new HashSet<>();
  for(T row:current){int id=uid.applyAsInt(row);active.add(id);known.remove(id);known.put(id,row);}
  while(known.size()>24)known.remove(known.keySet().iterator().next());
  List<T> result=new ArrayList<>(current);
  for(Map.Entry<Integer,T> e:known.entrySet())if(!active.contains(e.getKey()))result.add(retained.apply(e.getValue()));
  return result;
 }
}