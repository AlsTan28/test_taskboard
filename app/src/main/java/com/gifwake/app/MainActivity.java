package com.gifwake.app;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.io.*;

public class MainActivity extends Activity {
    private TextView status;
    private SharedPreferences prefs;
    private static final int PICK=100;
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(Bundle b){
        super.onCreate(b); prefs=getSharedPreferences("settings",0);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(Color.rgb(15,15,18));
        LinearLayout body=new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); body.setPadding(dp(24),dp(54),dp(24),dp(36)); scroll.addView(body); setContentView(scroll);
        TextView title=label("GIF Wake",32); body.addView(title); body.addView(label("Notification animation • Viber prototype",16));
        status=label("",14); body.addView(status);
        button(body,"1. Grant notification access",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        button(body,"2. Allow display over other apps",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
        button(body,"3. Import custom GIF",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/gif");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK);});
        Switch enabled=new Switch(this); enabled.setText("Enable Viber animations"); enabled.setChecked(prefs.getBoolean("enabled",false)); body.addView(enabled); enabled.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("enabled",c).apply());
        TextView duration=label("Playback: "+prefs.getInt("seconds",3)+" seconds",16);body.addView(duration);
        SeekBar seek=new SeekBar(this);seek.setMax(9);seek.setProgress(prefs.getInt("seconds",3)-1);body.addView(seek);seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){} public void onStopTrackingTouch(SeekBar b){} public void onProgressChanged(SeekBar b,int p,boolean u){duration.setText("Playback: "+(p+1)+" seconds");prefs.edit().putInt("seconds",p+1).apply();}});
        button(body,"Preview animation",()->{if(!gif().exists()){toast("Import a GIF first");return;}startActivity(new Intent(this,PlaybackActivity.class).putExtra("preview",true));});
        body.addView(label("Optional: immediate screen lock may disable biometric unlocking until you enter your PIN. Otherwise Android controls when the screen sleeps.",14));
        button(body,"Enable optional screen lock",()->{Intent i=new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,new ComponentName(this,LockAdmin.class));i.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,"Optional: lock after the animation, which may require your PIN next time.");startActivity(i);});
        button(body,"Disable optional screen lock",()->{DevicePolicyManager d=getSystemService(DevicePolicyManager.class);ComponentName c=new ComponentName(this,LockAdmin.class);if(d.isAdminActive(c))d.removeActiveAdmin(c);refresh();});
        body.addView(label("Animations run only when the screen is not interactive. No notification messages are stored or transmitted.",14));
    }
    private TextView label(String s,int size){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(Color.WHITE);v.setPadding(0,dp(8),0,dp(8));return v;}
    private void button(LinearLayout b,String text,Runnable run){Button v=new Button(this);v.setText(text);v.setAllCaps(false);v.setOnClickListener(w->run.run());b.addView(v);}
    private File gif(){return new File(getFilesDir(),"custom.gif");}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override protected void onResume(){super.onResume();if(status!=null)refresh();}
    private void refresh(){android.app.NotificationManager n=getSystemService(android.app.NotificationManager.class);boolean access=n.isNotificationListenerAccessGranted(new ComponentName(this,NotificationWatcher.class)); boolean admin=getSystemService(DevicePolicyManager.class).isAdminActive(new ComponentName(this,LockAdmin.class));status.setText("Notification access: "+(access?"Granted":"Missing")+"\nOverlay: "+(Settings.canDrawOverlays(this)?"Granted":"Missing")+"\nGIF: "+(gif().exists()?"Imported":"Not imported")+"\nImmediate lock: "+(admin?"Enabled":"Off"));}
    @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req!=PICK||result!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();File temp=new File(getFilesDir(),"import.tmp");
        new Thread(()->{try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(temp)){if(in==null)throw new IOException("Cannot open GIF");byte[] buf=new byte[8192];int r;long total=0;while((r=in.read(buf))!=-1){total+=r;if(total>25L*1024*1024)throw new IOException("GIF exceeds 25 MB");out.write(buf,0,r);}}catch(Exception e){temp.delete();runOnUiThread(()->toast("Import failed: "+e.getMessage()));return;}
        try{android.graphics.drawable.Drawable d=ImageDecoder.decodeDrawable(ImageDecoder.createSource(temp),(decoder,info,source)->{int w=info.getSize().getWidth(),h=info.getSize().getHeight();int max=Math.max(w,h);if(max>1080)decoder.setTargetSize(Math.max(1,w*1080/max),Math.max(1,h*1080/max));});if(!(d instanceof AnimatedImageDrawable))throw new IOException("Choose an animated GIF");android.system.Os.rename(temp.getAbsolutePath(),gif().getAbsolutePath());runOnUiThread(()->{refresh();toast("GIF imported");});}catch(Exception e){temp.delete();runOnUiThread(()->toast("Import failed: "+e.getMessage()));}}).start();
    }
}
