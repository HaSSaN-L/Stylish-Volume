package app.volumestyles;
import android.app.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
final class LicenseNotices {
 static void show(Activity a){
  String[] names={"THIRD_PARTY_NOTICES.txt","stylish-volume-LICENSE.txt","volume-plus-plus-LICENSE.txt","shizuku-api-LICENSE.txt","apache-2.0-LICENSE.txt"};
  StringBuilder body=new StringBuilder();
  try{
   for(String name:names){body.append(name).append("\n\n");try(Reader reader=new InputStreamReader(a.getAssets().open(name),StandardCharsets.UTF_8)){char[] buffer=new char[2048];int count;while((count=reader.read(buffer))!=-1)body.append(buffer,0,count);}body.append("\n\n");}
   TextView text=Ui.text(a,body.toString(),13,Ui.text(a));int p=Ui.dp(a,20);text.setPadding(p,p,p,p);text.setTextIsSelectable(true);
   ScrollView scroll=new ScrollView(a);scroll.addView(text);new AlertDialog.Builder(a).setTitle("Open-source licenses").setView(scroll).setPositiveButton("Close",null).show();
  }catch(IOException e){Toast.makeText(a,"Could not open the bundled licenses",Toast.LENGTH_LONG).show();}
 }
}
