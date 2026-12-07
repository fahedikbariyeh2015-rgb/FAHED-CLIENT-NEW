package com.fahed.client;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Build;
import android.os.IBinder;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import java.util.*;

public class OverlayService extends Service {
    private WindowManager wm; private View bubble, panel; private WindowManager.LayoutParams bubbleParams, panelParams; private boolean open=false;
    private final int BG=0xF20B1020, PURPLE=0xFF8B5CF6, CYAN=0xFF22D3EE, WHITE=0xFFF4F6FF, MUTED=0xFFB5BED3;
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(){ super.onCreate(); wm=(WindowManager)getSystemService(WINDOW_SERVICE); startForegroundNotice(); showBubble(); }
    private void startForegroundNotice(){
        String channel="fahed_overlay"; if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(channel,"FAHED floating client",NotificationManager.IMPORTANCE_LOW); ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}
        Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,channel):new Notification.Builder(this);
        startForeground(7,b.setContentTitle("FAHED CLIENT is ready").setContentText("Tap the floating FAHED button to open the client.").setSmallIcon(android.R.drawable.ic_menu_view).build());
    }
    private GradientDrawable shape(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));d.setStroke(dp(1),stroke);return d;}
    private WindowManager.LayoutParams params(int w,int h,int gravity){int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,h,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);p.gravity=gravity;return p;}
    private void showBubble(){
        TextView t=new TextView(this);t.setText("F");t.setTextColor(WHITE);t.setTextSize(21);t.setTypeface(null,Typeface.BOLD);t.setGravity(Gravity.CENTER);t.setBackground(shape(0xFF211344,PURPLE));bubble=t;
        bubbleParams=params(dp(54),dp(54),Gravity.TOP|Gravity.START);bubbleParams.x=dp(12);bubbleParams.y=dp(140);wm.addView(bubble,bubbleParams);
        t.setOnClickListener(v->{if(open)hidePanel();else showPanel();});
        t.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View v,android.view.MotionEvent e){if(e.getAction()==0){sx=e.getRawX();sy=e.getRawY();ox=bubbleParams.x;oy=bubbleParams.y;moved=false;return false;}if(e.getAction()==2){int dx=(int)(e.getRawX()-sx),dy=(int)(e.getRawY()-sy);if(Math.abs(dx)+Math.abs(dy)>dp(8)){moved=true;bubbleParams.x=ox+dx;bubbleParams.y=oy+dy;wm.updateViewLayout(bubble,bubbleParams);return true;}}return false;}});
    }
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    private void showPanel(){
        if(panel!=null)return; open=true; LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(14),dp(12),dp(14),dp(12));root.setBackground(shape(BG,PURPLE));
        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);TextView title=text("FAHED CLIENT",19,WHITE);title.setTypeface(null,1);head.addView(title,new LinearLayout.LayoutParams(0,dp(42),1));Button close=new Button(this);close.setText("×");close.setOnClickListener(v->hidePanel());head.addView(close);root.addView(head);
        TextView hint=text("1,000 FEATURE MASTER PLAN  •  PROTOTYPE",10,CYAN);hint.setPadding(0,dp(4),0,dp(12));root.addView(hint);
        ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
        String[] cats={"Corner button","Main window","HUD","Crosshair","Performance","Visual effects","Animations","Widgets","Game information","Appearance","Controls","Profiles","Presets","Notifications","Audio","Display","Navigation","Quick tools","World tools","Player tools","Inventory","Coordinates","Timers","Statistics","Network","Accessibility","Touch controls","Layout editor","Themes","Backgrounds","Buttons","Panels","Shortcuts","Storage","Backup","Import and export","Security","Startup","Updates","Diagnostics","Minecraft tools","Streamer tools","Recording tools","Screenshots","Customization","Advanced settings","Experimental","About","Help","Future features"};
        SharedPreferences prefs=getSharedPreferences("features",0);
        for(int c=0;c<50;c++){
            TextView ch=text(String.format(java.util.Locale.US,"CATEGORY %02d  •  %s",c+1,cats[c]),14,CYAN);ch.setTypeface(null,1);ch.setPadding(0,dp(12),0,dp(6));list.addView(ch);
            for(int n=0;n<20;n++){int id=c*20+n+1;String key="f"+id;Switch sw=new Switch(this);sw.setText(String.format(java.util.Locale.US,"%03d  Feature %03d",id,id));sw.setTextColor(WHITE);sw.setTextSize(13);sw.setChecked(prefs.getBoolean(key,false));sw.setOnCheckedChangeListener((button,checked)->{prefs.edit().putBoolean(key,checked).apply();if(checked)showWidget(id);else removeWidget(id);});list.addView(sw);}
        }
        scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));for(int id=1;id<=1000;id++){if(prefs.getBoolean("f"+id,false))showWidget(id);}panel=root;panelParams=params(dp(340),dp(560),Gravity.CENTER);panelParams.flags=WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;wm.addView(panel,panelParams);
    }
    private final Map<Integer,View> widgets=new HashMap<>();
    private void showWidget(int id){if(widgets.containsKey(id))return;TextView w=text("FAHED  •  FEATURE "+id,13,WHITE);w.setPadding(dp(12),dp(9),dp(12),dp(9));w.setBackground(shape(0xEE171F36,CYAN));SharedPreferences prefs=getSharedPreferences("features",0);WindowManager.LayoutParams p=params(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,Gravity.CENTER);p.flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;p.x=prefs.getInt("wx"+id,0);p.y=prefs.getInt("wy"+id,0);wm.addView(w,p);widgets.put(id,w);w.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;public boolean onTouch(View v,android.view.MotionEvent e){if(e.getAction()==0){sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;return true;}if(e.getAction()==2){p.x=ox+(int)(e.getRawX()-sx);p.y=oy+(int)(e.getRawY()-sy);wm.updateViewLayout(w,p);return true;}if(e.getAction()==1){prefs.edit().putInt("wx"+id,p.x).putInt("wy"+id,p.y).apply();return true;}return true;}});}
    private void removeWidget(int id){View v=widgets.remove(id);if(v!=null)wm.removeView(v);}
    private void hidePanel(){if(panel!=null){wm.removeView(panel);panel=null;}open=false;}
    @Override public int onStartCommand(Intent i,int f,int startId){return START_STICKY;}
    @Override public void onDestroy(){hidePanel();for(View v:widgets.values())wm.removeView(v);widgets.clear();if(bubble!=null)wm.removeView(bubble);super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
