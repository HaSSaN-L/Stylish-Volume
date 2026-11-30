package app.volumestyles;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
/** Bounded local records, independent of Android so persistence can be tested. */
final class DiagnosticStore {
 static final int EVENT_LIMIT=65536,STACK_LIMIT=32768,REPORT_LIMIT=122880;
 private final File directory;private String lastEvent="";private long lastTime;
 DiagnosticStore(File directory)throws IOException{this.directory=directory;if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("Cannot create diagnostics directory");}
 static String bounded(String text,int maximum){if(text==null||maximum<=0)return "";if(text.length()<=maximum)return text;String suffix="\n[truncated]\n";return maximum<=suffix.length()?text.substring(0,maximum):text.substring(0,maximum-suffix.length())+suffix;}
 static String stack(Throwable error){LimitedWriter writer=new LimitedWriter(STACK_LIMIT);error.printStackTrace(new PrintWriter(writer));return writer.toString();}
 synchronized void event(String area,String text,long time)throws IOException{String key=bounded(area,200)+": "+bounded(text,4096);if(key.equals(lastEvent)&&time>=lastTime&&time-lastTime<60000)return;lastEvent=key;lastTime=time;File current=new File(directory,"events.log");byte[] line=(Instant.ofEpochMilli(time)+" "+key+"\n").getBytes(StandardCharsets.UTF_8);if(current.length()+line.length>EVENT_LIMIT)Files.move(current.toPath(),new File(directory,"previous.log").toPath(),StandardCopyOption.REPLACE_EXISTING);try(FileOutputStream stream=new FileOutputStream(current,true)){stream.write(line);}}
 synchronized void crash(String thread,Throwable error,long time)throws IOException{write("crash.txt",Instant.ofEpochMilli(time)+"\nThread: "+bounded(thread,200)+"\n"+stack(error));write("crash.pending","1");}
 private void write(String name,String text)throws IOException{File target=new File(directory,name),temp=new File(directory,name+".tmp");try(FileOutputStream stream=new FileOutputStream(temp)){stream.write(text.getBytes(StandardCharsets.UTF_8));stream.getFD().sync();}Files.move(temp.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING);}
 synchronized boolean pending(){return new File(directory,"crash.pending").isFile();}
 synchronized void acknowledge()throws IOException{Files.deleteIfExists(new File(directory,"crash.pending").toPath());}
 synchronized String report(String header)throws IOException{StringBuilder out=new StringBuilder(header);out.append("\n\nLAST SAVED JAVA CRASH\n").append(read("crash.txt",STACK_LIMIT+1024));out.append("\nRECENT APP EVENTS\n").append(read("events.log",EVENT_LIMIT));out.append("\nEARLIER APP EVENTS\n").append(read("previous.log",EVENT_LIMIT));return bounded(out.toString(),REPORT_LIMIT);}
 private String read(String name,int limit)throws IOException{File file=new File(directory,name);if(!file.isFile())return "None recorded.\n";try(InputStream stream=new FileInputStream(file);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buffer=new byte[4096];int count;while(out.size()<limit&&(count=stream.read(buffer,0,Math.min(buffer.length,limit-out.size())))>0)out.write(buffer,0,count);return out.toString(StandardCharsets.UTF_8.name());}}
 synchronized void clear()throws IOException{for(String name:new String[]{"events.log","previous.log","crash.txt","crash.pending","crash.txt.tmp","crash.pending.tmp"})Files.deleteIfExists(new File(directory,name).toPath());lastEvent="";lastTime=0;}
 static boolean shareName(String name){return name!=null&&name.matches("stylish-volume-log-[a-f0-9]{32}\\.txt");}
 static boolean readOnly(String mode){return "r".equals(mode);}
 private static final class LimitedWriter extends Writer {private final StringBuilder out=new StringBuilder();private final int maximum;LimitedWriter(int maximum){this.maximum=maximum;}@Override public void write(char[] text,int offset,int count){int size=Math.min(count,maximum-out.length());if(size>0)out.append(text,offset,size);}@Override public void flush(){}@Override public void close(){}@Override public String toString(){return out.toString();}}
}
