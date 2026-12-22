package com.mitansh.ios16launcher;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.content.Intent;
import android.content.Context;
import org.json.JSONArray;import org.json.JSONObject;import java.util.concurrent.ConcurrentHashMap;
public class NotificationBridge extends NotificationListenerService {
 private static final ConcurrentHashMap<String,StatusBarNotification> items=new ConcurrentHashMap<>();
 @Override public void onNotificationPosted(StatusBarNotification s){items.put(s.getKey(),s);}
 @Override public void onNotificationRemoved(StatusBarNotification s){items.remove(s.getKey());}
 @Override public void onListenerConnected(){StatusBarNotification[] a=getActiveNotifications();if(a!=null)for(StatusBarNotification s:a)items.put(s.getKey(),s);}
 public static String json(){JSONArray a=new JSONArray();for(StatusBarNotification s:items.values()){try{JSONObject o=new JSONObject();o.put("key",s.getKey());o.put("app",s.getPackageName());CharSequence t=s.getNotification().extras.getCharSequence("android.title"),x=s.getNotification().extras.getCharSequence("android.text");o.put("title",t==null?s.getPackageName():t.toString());o.put("text",x==null?"":x.toString());o.put("when","now");a.put(o);}catch(Exception ignored){}}return a.toString();}
 public static void open(Context c,String key){StatusBarNotification s=items.get(key);if(s!=null&&s.getNotification().contentIntent!=null)try{s.getNotification().contentIntent.send();}catch(Exception ignored){}}
}
