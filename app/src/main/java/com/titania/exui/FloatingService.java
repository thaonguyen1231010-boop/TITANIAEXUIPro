package com.titania.exui;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

public class FloatingService extends Service {

    private WindowManager wm;
    private LinearLayout root;
    private WindowManager.LayoutParams lp;
    private WebView web;
    private SharedPreferences prefs;

    private static final String[] FEATURES = {
        "nhe_tam", "fix_rung", "fix_giat", "fix_fps", "can_nhay"
    };

    private static final String HTML =
        "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
        "<meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no'>" +
        "<style>*{margin:0;padding:0;box-sizing:border-box;font-family:-apple-system,'Segoe UI',Roboto,sans-serif;-webkit-tap-highlight-color:transparent}" +
        "html,body{background:transparent;user-select:none;-webkit-user-select:none}" +
        ".panel{background:linear-gradient(160deg,#0a0e18 0%,#0d1220 55%,#060a12 100%);border:1px solid rgba(0,243,255,0.35);border-radius:16px;padding:14px;box-shadow:0 0 24px rgba(0,243,255,0.18),inset 0 1px 0 rgba(255,255,255,0.06);position:relative;overflow:hidden}" +
        ".panel::before{content:'';position:absolute;top:0;left:0;right:0;height:2px;background:linear-gradient(90deg,#00f3ff,#ffea00,#00f3ff);background-size:200% 100%;animation:bar 3s linear infinite}" +
        "@keyframes bar{0%{background-position:100% 0}100%{background-position:-100% 0}}" +
        ".head{display:flex;justify-content:space-between;align-items:center;margin-bottom:8px}" +
        ".logo{font-size:13px;font-weight:900;letter-spacing:1.5px;color:#00f3ff;text-shadow:0 0 10px rgba(0,243,255,0.7);text-transform:uppercase}" +
        ".badge{padding:2px 8px;border-radius:99px;background:rgba(255,234,0,0.15);color:#ffea00;font-size:9px;font-weight:800}" +
        ".status{display:flex;justify-content:space-between;font-size:10px;color:#5a6478;margin-bottom:10px}" +
        ".core{height:2px;background:linear-gradient(90deg,transparent,#00f3ff,transparent);margin:10px 0;border-radius:1px;box-shadow:0 0 8px #00f3ff}" +
        ".row{display:flex;align-items:center;justify-content:space-between;padding:10px 10px;border-radius:10px;margin-bottom:6px;background:rgba(255,255,255,0.02);border:1px solid rgba(255,255,255,0.05);transition:all 0.25s;position:relative;overflow:hidden;cursor:pointer}" +
        ".row:active{transform:scale(0.98)}" +
        ".row.on{background:linear-gradient(90deg,rgba(0,243,255,0.12),rgba(0,243,255,0.02));border-color:rgba(0,243,255,0.35);box-shadow:0 0 12px rgba(0,243,255,0.15)}" +
        ".row.on::before{content:'';position:absolute;left:0;top:0;bottom:0;width:3px;background:#00f3ff;box-shadow:0 0 12px #00f3ff}" +
        ".info{display:flex;align-items:center;gap:10px;flex:1}" +
        ".icon{width:32px;height:32px;border-radius:9px;background:rgba(0,243,255,0.08);display:flex;align-items:center;justify-content:center;font-size:16px;border:1px solid rgba(0,243,255,0.2);transition:all 0.25s;flex-shrink:0}" +
        ".row.on .icon{background:rgba(0,243,255,0.22);border-color:#00f3ff;box-shadow:0 0 10px rgba(0,243,255,0.4)}" +
        ".text{display:flex;flex-direction:column;gap:2px}" +
        ".name{font-size:12.5px;font-weight:800;color:#e8f0ff}" +
        ".row.on .name{color:#00f3ff}" +
        ".desc{font-size:9.5px;color:#5a6478;text-transform:uppercase;font-weight:700}" +
        ".row.on .desc{color:#7bc9d9}" +
        ".switch{width:44px;height:24px;border-radius:24px;background:#1a2130;position:relative;transition:all 0.25s;border:1px solid rgba(255,255,255,0.08);flex-shrink:0}" +
        ".switch::after{content:'';position:absolute;top:2px;left:2px;width:18px;height:18px;border-radius:50%;background:#3d4859;transition:all 0.25s}" +
        ".row.on .switch{background:linear-gradient(90deg,#00f3ff,#00c8d6);border-color:#00f3ff;box-shadow:0 0 12px rgba(0,243,255,0.5)}" +
        ".row.on .switch::after{left:22px;background:#fff}" +
        ".foot{display:flex;gap:8px;margin-top:10px}" +
        ".btn{flex:1;padding:10px;border-radius:8px;border:1px solid rgba(255,51,85,0.4);background:rgba(255,51,85,0.1);color:#ff3355;font-size:11px;font-weight:900;cursor:pointer}" +
        ".btn:active{background:#ff3355;color:#000}" +
        "</style></head><body>" +
        "<div class='panel'>" +
        "<div class='head'><div class='logo'>⚡ TITANIA EXUI</div><div class='badge'>v1.0</div></div>" +
        "<div class='status'><span id='stText'>0/5 ACTIVE</span><span id='stCore'>CORE IDLE</span></div>" +
        "<div class='core'></div><div id='list'></div>" +
        "<div class='foot'><button class='btn' onclick='closeApp()'>✕ ĐÓNG</button></div>" +
        "</div>" +
        "<script>" +
        "const F=[{k:'nhe_tam',n:'Nhẹ Tâm',d:'Light Aim',i:'🎯'},{k:'fix_rung',n:'Fix Rung',d:'Anti-Shake',i:'🛡'},{k:'fix_giat',n:'Fix Giật',d:'Anti-Recoil',i:'🔫'},{k:'fix_fps',n:'Fix Drop FPS',d:'Performance',i:'⚡'},{k:'can_nhay',n:'Cân Nhạy 0',d:'Zero Sens',i:'🎚'}];" +
        "let S={};try{S=JSON.parse(TitaniaBridge.loadState())}catch(e){}" +
        "function R(){const l=document.getElementById('list');l.innerHTML='';let o=0;" +
        "F.forEach(f=>{const v=!!S[f.k];if(v)o++;const r=document.createElement('div');r.className='row'+(v?' on':'');" +
        "r.innerHTML=\"<div class='info'><div class='icon'>\"+f.i+\"</div><div class='text'><div class='name'>\"+f.n+\"</div><div class='desc'>\"+f.d+\"</div></div></div><div class='switch'></div>\";" +
        "r.onclick=()=>{S[f.k]=!S[f.k];P();R();};l.appendChild(r);});" +
        "document.getElementById('stText').textContent=o+'/5 ACTIVE';" +
        "const c=document.getElementById('stCore');c.textContent=o>0?'CORE ON':'CORE IDLE';c.style.color=o>0?'#00ff88':'#5a6478';}" +
        "function P(){try{TitaniaBridge.saveState(JSON.stringify(S))}catch(e){}}" +
        "function closeApp(){try{TitaniaBridge.close()}catch(e){}}" +
        "R();</script></body></html>";

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences("exui_state", MODE_PRIVATE);
        startForegroundNotif();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        buildOverlay();
    }

        private void startForegroundNotif() {
        String channelId = "exui";
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) {
                NotificationChannel channel = new NotificationChannel(
                        channelId, "Titania EXUI", NotificationManager.IMPORTANCE_LOW);
                nm.createNotificationChannel(channel);
            }
            builder = new Notification.Builder(this, channelId);
        } else {
            builder = new Notification.Builder(this);
        }

        Notification n = builder
                .setContentTitle("Titania EXUI")
                .setContentText("Overlay dang chay")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build();
        startForeground(1, n);
    }


    private void buildOverlay() {
        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        lp = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );

        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 60;
        lp.y = 180;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        TextView handle = new TextView(this);
        handle.setText("⋮⋮  TITANIA EXUI  ⋮⋮");
        handle.setTextColor(0xFF00F3FF);
        handle.setTextSize(12);
        handle.setGravity(Gravity.CENTER);
        handle.setPadding(30, 16, 30, 16);
        handle.setBackgroundColor(0x5500F3FF);

        handle.setOnTouchListener(new View.OnTouchListener() {
            float dx, dy; int ox, oy;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dx = e.getRawX(); dy = e.getRawY();
                        ox = lp.x; oy = lp.y;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = ox + (int)(e.getRawX() - dx);
                        lp.y = oy + (int)(e.getRawY() - dy);
                        wm.updateViewLayout(root, lp);
                        return true;
                }
                return false;
            }
        });

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setBackgroundColor(0x00000000);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "TitaniaBridge");
        web.loadDataWithBaseURL(null, HTML, "text/html", "UTF-8", null);

        root.addView(handle, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(web, new LinearLayout.LayoutParams(dp(340), dp(520)));

        wm.addView(root, lp);
    }

    private class Bridge {
        @JavascriptInterface
        public String loadState() {
            try {
                JSONObject o = new JSONObject();
                for (String k : FEATURES) o.put(k, prefs.getBoolean(k, false));
                return o.toString();
            } catch (Exception e) { return "{}"; }
        }

        @JavascriptInterface
        public void saveState(String json) {
            try {
                JSONObject o = new JSONObject(json);
                SharedPreferences.Editor ed = prefs.edit();
                for (String k : FEATURES) ed.putBoolean(k, o.optBoolean(k, false));
                ed.apply();
            } catch (Exception e) {}
        }

        @JavascriptInterface
        public void close() {
            stopSelf();
        }
    }

    private int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (wm != null && root != null) wm.removeView(root);
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
