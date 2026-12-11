package com.gifwake.app;
import android.app.Notification;
import android.content.Intent;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.io.File;

public class NotificationWatcher extends NotificationListenerService {
    private long last=-10000;
    @Override public void onNotificationPosted(StatusBarNotification sbn){
        if(sbn==null||!"com.viber.voip".equals(sbn.getPackageName()))return;
        Notification n=sbn.getNotification();
        if(n==null||(n.flags & (Notification.FLAG_GROUP_SUMMARY|Notification.FLAG_ONGOING_EVENT))!=0)return;
        if(!getSharedPreferences("settings",0).getBoolean("enabled",false)||!Settings.canDrawOverlays(this)||!new File(getFilesDir(),"custom.gif").exists())return;
        if(getSystemService(PowerManager.class).isInteractive())return;
        long now=SystemClock.elapsedRealtime();if(now-last<5000)return;last=now;
        try{startActivity(new Intent(this,PlaybackActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}catch(RuntimeException e){android.util.Log.w("GifWake","Playback launch failed",e);}
    }
}
