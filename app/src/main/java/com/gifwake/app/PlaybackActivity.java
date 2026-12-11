package com.gifwake.app;
import android.app.Activity;
import android.app.KeyguardManager;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.widget.*;
import java.io.File;

public class PlaybackActivity extends Activity {
    private final Handler handler=new Handler(Looper.getMainLooper());
    private AnimatedImageDrawable animation;
    private boolean preview;
    private final Runnable end=()->{if(!preview && hasWindowFocus() && getSystemService(KeyguardManager.class).isKeyguardLocked()) {DevicePolicyManager d=getSystemService(DevicePolicyManager.class);if(d.isAdminActive(new ComponentName(this,LockAdmin.class)))try{d.lockNow();}catch(RuntimeException ignored){}}finish();};
    @Override public void onCreate(Bundle b){super.onCreate(b);preview=getIntent().getBooleanExtra("preview",false);setShowWhenLocked(!preview);setTurnScreenOn(!preview);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_SECURE);
        WindowManager.LayoutParams lp=getWindow().getAttributes();lp.screenBrightness=0.35f;getWindow().setAttributes(lp);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(Color.BLACK);ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);FrameLayout.LayoutParams p=new FrameLayout.LayoutParams((int)(getResources().getDisplayMetrics().widthPixels*.78), (int)(getResources().getDisplayMetrics().heightPixels*.6),Gravity.CENTER);frame.addView(image,p);frame.setOnClickListener(v->finish());image.setOnClickListener(v->finish());setContentView(frame);
        try{Drawable d=ImageDecoder.decodeDrawable(ImageDecoder.createSource(new File(getFilesDir(),"custom.gif")),(decoder,info,source)->{int w=info.getSize().getWidth(),h=info.getSize().getHeight(),max=Math.max(w,h);if(max>1080)decoder.setTargetSize(Math.max(1,w*1080/max),Math.max(1,h*1080/max));});image.setImageDrawable(d);if(d instanceof AnimatedImageDrawable){animation=(AnimatedImageDrawable)d;animation.setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);animation.start();}else{finish();return;}}catch(Exception e){finish();return;}
        handler.postDelayed(end,1000L*getSharedPreferences("settings",0).getInt("seconds",3));
    }
    @Override protected void onStop(){super.onStop();finish();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(animation!=null)animation.stop();super.onDestroy();}
}
