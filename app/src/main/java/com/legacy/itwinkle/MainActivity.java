package com.legacy.itwinkle;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.net.*;
import android.webkit.*;
import android.view.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONArray;

public class MainActivity extends Activity {
 private WebView web;
 private final ExecutorService io=Executors.newSingleThreadExecutor();
 private final AtomicBoolean busy=new AtomicBoolean();
 private volatile boolean destroyed=false;
 @Override public void onCreate(Bundle state){
  super.onCreate(state); web=new WebView(this); web.setBackgroundColor(0xff101821); setContentView(web);
  if(android.os.Build.VERSION.SDK_INT>=35) web.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets x=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(x.left,x.top,x.right,x.bottom);return i;});
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);
  web.addJavascriptInterface(new Bridge(),"Lights");
  web.setWebChromeClient(new WebChromeClient());
  web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
  web.loadUrl("file:///android_asset/index.html");
 }
 private void js(String code){runOnUiThread(()->{if(!destroyed)web.evaluateJavascript(code,null);});}
 private void report(String msg){js("window.transportDone("+org.json.JSONObject.quote(msg)+")");}
 public class Bridge {
  @JavascriptInterface public String ip(){return getPreferences(0).getString("ip","192.168.1.100");}
  @JavascriptInterface public void wifi(){runOnUiThread(()->startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)));}
  @JavascriptInterface public boolean send(String host,String payload){
   if(destroyed||!busy.compareAndSet(false,true))return false;
   try {
    if(!host.matches("(?:[0-9]{1,3}\\.){3}[0-9]{1,3}"))throw new IllegalArgumentException("Enter a numeric IPv4 address");
    for(String part:host.split("\\."))if(Integer.parseInt(part)>255)throw new IllegalArgumentException("Invalid IPv4 address");
    JSONArray rows=new JSONArray(payload); if(rows.length()<1||rows.length()>80)throw new IllegalArgumentException("Invalid frame");
    String[] cmds=new String[rows.length()];
    for(int i=0;i<rows.length();i++){JSONArray a=rows.getJSONArray(i);String kind=a.getString(0);switch(kind){case "on":cmds[i]=Protocol.ON;break;case "off":cmds[i]=Protocol.OFF;break;case "wave":cmds[i]=Protocol.WAVE;break;case "raw":cmds[i]=NativeProtocol.raw(a.getString(1));break;case "native":cmds[i]=NativeProtocol.packet(a.getInt(1),a.getInt(2),a.getInt(3),a.getInt(4),a.getInt(5));break;case "rgb":cmds[i]=Protocol.color(a.getInt(1),a.getInt(2),a.getInt(3),a.getInt(4),a.getInt(5));break;default:throw new IllegalArgumentException("Unknown command");}}
    getPreferences(0).edit().putString("ip",host).apply();
    io.execute(()->{String message;try{ConnectivityManager cm=getSystemService(ConnectivityManager.class);Network wifi=null;for(Network n:cm.getAllNetworks()){NetworkCapabilities cap=cm.getNetworkCapabilities(n);if(cap!=null&&cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)){wifi=n;break;}}if(wifi==null)throw new IllegalStateException("No Wi-Fi connection");InetAddress addr=InetAddress.getByName(host);try(DatagramSocket sock=new DatagramSocket()){wifi.bindSocket(sock);for(String cmd:cmds){byte[] data=Protocol.bytes(cmd);for(int i=0;i<(cmd.length()==20?5:3);i++){sock.send(new DatagramPacket(data,data.length,addr,Protocol.PORT));Thread.sleep(35);}Thread.sleep(70);}}message="Commands sent • no acknowledgement";}catch(Exception e){message="Send failed: "+e.getMessage();}finally{busy.set(false);}report(message);});
    return true;
   }catch(Exception e){busy.set(false);report("Send failed: "+e.getMessage());return false;}
  }
 }
 @Override protected void onPause(){js("window.pauseLive && window.pauseLive()");super.onPause();}
 @Override protected void onDestroy(){destroyed=true;io.shutdownNow();web.removeJavascriptInterface("Lights");web.destroy();super.onDestroy();}
}
