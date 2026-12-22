package com.mitansh.ios16launcher;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.media.AudioManager;
import android.hardware.camera2.CameraManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.view.View;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    private boolean torchOn = false;
    private String cameraId;
    private final AudioManager audio() { return (AudioManager)getSystemService(AUDIO_SERVICE); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        webView = new WebView(this); webView.setBackgroundColor(0xFF000000); webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        WebSettings s=webView.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true); s.setSupportZoom(false);
        webView.addJavascriptInterface(new Bridge(), "AndroidBridge"); webView.setWebChromeClient(new WebChromeClient()); setContentView(webView); webView.loadUrl("file:///android_asset/index.html");
    }

    private void launch(String pkg, String action) {
        try { Intent i=null; if(pkg!=null){i=getPackageManager().getLaunchIntentForPackage(pkg);} if(i==null && action!=null)i=new Intent(action); if(i!=null){i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);} else Toast.makeText(this,"App not available",Toast.LENGTH_SHORT).show(); }
        catch(Exception e){Toast.makeText(this,"Cannot open this app",Toast.LENGTH_SHORT).show();}
    }
    private class Bridge {
        @JavascriptInterface public boolean launchApp(String key) {
            final String k=key;
            final boolean supported = java.util.Arrays.asList("phone","msg","safari","mail","cam","maps","clock","cal","photos","files","set","store","music","calc").contains(k);
            if (!supported) return false;
            runOnUiThread(()->{
                switch(k){
                    case "phone": launch("com.google.android.dialer",Intent.ACTION_DIAL); break;
                    case "msg": launch("com.google.android.apps.messaging",Intent.ACTION_MAIN); break;
                    case "safari": launch("com.android.chrome",Intent.ACTION_VIEW); break;
                    case "mail": launch("com.google.android.gm",Intent.ACTION_MAIN); break;
                    case "cam": launch(null,"android.media.action.IMAGE_CAPTURE"); break;
                    case "maps": launch("com.google.android.apps.maps",Intent.ACTION_VIEW); break;
                    case "clock": launch("com.google.android.deskclock",null); break;
                    case "cal": launch("com.google.android.calendar",null); break;
                    case "photos": launch("com.google.android.apps.photos",null); break;
                    case "files": launch("com.google.android.documentsui",Intent.ACTION_OPEN_DOCUMENT); break;
                    case "set": startActivity(new Intent(Settings.ACTION_SETTINGS)); break;
                    case "store": launch("com.android.vending",null); break;
                    case "music": launch("com.google.android.apps.youtube.music",Intent.ACTION_MAIN); break;
                    case "calc": launch("com.google.android.calculator",null); break;
                    default: Toast.makeText(MainActivity.this,"This app isn't mapped on this device yet",Toast.LENGTH_SHORT).show(); break;
                }
            }); return true;
        }
        @JavascriptInterface public void openInternetPanel(){runOnUiThread(()->{try{startActivity(new Intent("android.settings.panel.action.INTERNET_CONNECTIVITY"));}catch(Exception e){startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));}});}
        @JavascriptInterface public void openBluetoothPanel(){runOnUiThread(()->{try{startActivity(new Intent("android.settings.panel.action.BLUETOOTH"));}catch(Exception e){startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));}});}
        @JavascriptInterface public void toggleFlashlight(){runOnUiThread(()->{try{CameraManager cm=(CameraManager)getSystemService(CAMERA_SERVICE);if(cameraId==null)cameraId=cm.getCameraIdList()[0];torchOn=!torchOn;cm.setTorchMode(cameraId,torchOn);}catch(Exception e){torchOn=false;Toast.makeText(MainActivity.this,"Flashlight unavailable",Toast.LENGTH_SHORT).show();}});}
        @JavascriptInterface public void setVolume(int percent){runOnUiThread(()->{AudioManager a=audio();int max=a.getStreamMaxVolume(AudioManager.STREAM_MUSIC);a.setStreamVolume(AudioManager.STREAM_MUSIC,Math.max(0,Math.min(max,Math.round(max*percent/100f))),0);});}
        @JavascriptInterface public void setBrightness(int value){runOnUiThread(()->{try{if(!Settings.System.canWrite(MainActivity.this)){Intent i=new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:"+getPackageName()));startActivity(i);return;}Settings.System.putInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,Math.max(10,Math.min(255,value)));}catch(Exception ignored){}});}
        @JavascriptInterface public String getNotifications(){return NotificationBridge.json();}
        @JavascriptInterface public void openNotificationAccess(){runOnUiThread(()->startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")));}
        @JavascriptInterface public void openNotification(String key){NotificationBridge.open(MainActivity.this,key);}
    }
    @Override public void onBackPressed(){if(webView!=null)webView.evaluateJavascript("if(document.getElementById('recents').classList.contains('show'))hideRecents();else if(document.getElementById('cc').classList.contains('open'))document.getElementById('cc').classList.remove('open');else if(document.getElementById('ns').classList.contains('open'))document.getElementById('ns').classList.remove('open');else closeApp();",null);else super.onBackPressed();}
    @Override protected void onDestroy(){if(webView!=null){webView.destroy();webView=null;}super.onDestroy();}
}
