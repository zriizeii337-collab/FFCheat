package com.zvorrs.ffcheat;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class PanelService extends Service {
    private WindowManager wm;
    private View panelView;
    private WindowManager.LayoutParams params;
    private Handler handler = new Handler(Looper.getMainLooper());
    private TextView tvTimer;
    private long loginTime;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        SharedPreferences pref = getSharedPreferences("ZvorrsPref", Context.MODE_PRIVATE);
        loginTime = pref.getLong("login_time", 0);

        int type = (Build.VERSION.SDK_INT >= 26)
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
                
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 100;
        params.y = 100;

        panelView = LayoutInflater.from(this).inflate(R.layout.panel_layout, null);
        
        panelView.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        wm.updateViewLayout(panelView, params);
                        return true;
                }
                return false;
            }
        });

        wm.addView(panelView, params);

        Switch swAim = panelView.findViewById(R.id.swAim);
        Switch swEsp = panelView.findViewById(R.id.swEsp);
        Button btnWa = panelView.findViewById(R.id.btnWa);
        tvTimer = panelView.findViewById(R.id.tvTimer);

        swAim.setOnCheckedChangeListener((v, isChecked) -> 
            Toast.makeText(this, "Aim Assist: " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show());
        
        swEsp.setOnCheckedChangeListener((v, isChecked) -> 
            Toast.makeText(this, "ESP Line: " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show());

        btnWa.setOnClickListener(v -> {
            // NOMOR WA LO UDAH DIMASUKIN DI SINI
            String nomorWa = "6288242676472"; 
            String pesan = "Halo Admin, saya mau perpanjang key Zvorrs.";
            try {
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse("https://wa.me/" + nomorWa + "?text=" + Uri.encode(pesan)));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception e) {
                Toast.makeText(this, "WhatsApp tidak ditemukan", Toast.LENGTH_SHORT).show();
            }
        });

        mulaiTimer();
    }

    private void mulaiTimer() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                long currentTime = System.currentTimeMillis();
                long sisaWaktu = (24 * 60 * 60 * 1000L) - (currentTime - loginTime);

                if (sisaWaktu <= 0) {
                    tvTimer.setText("Sisa Waktu: EXPIRED");
                    Toast.makeText(PanelService.this, "Key Expired! Silakan login ulang.", Toast.LENGTH_LONG).show();
                    stopSelf();
                    return;
                }

                long jam = sisaWaktu / (60 * 60 * 1000);
                long menit = (sisaWaktu % (60 * 60 * 1000)) / (60 * 1000);
                long detik = (sisaWaktu % (60 * 1000)) / 1000;

                tvTimer.setText(String.format("Sisa Waktu: %02d:%02d:%02d", jam, menit, detik));
                handler.postDelayed(this, 1000);
            }
        }, 0);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (panelView != null) wm.removeView(panelView);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
