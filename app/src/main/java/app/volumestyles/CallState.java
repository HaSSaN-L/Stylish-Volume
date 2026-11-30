package app.volumestyles;
/** AudioManager modes: cellular/communication and their redirected equivalents. */
final class CallState {
 static boolean active(int mode){return mode==2||mode==3||mode==5||mode==6;}
 static int main(int configured,int mode){return active(mode)?0:configured;}
 static boolean handleKeys(int mode){return mode==0||active(mode);}
}
