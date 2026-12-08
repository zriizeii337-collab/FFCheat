package com.zvorrs.ffcheat;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {
    private static final String MASTER_KEY = "ZVORRS-24H-VIP"; 
    private static final long DURASI_24_JAM = 24 * 60 * 60 * 1000L;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);

        SharedPreferences pref = getSharedPreferences("ZvorrsPref", Context.MODE_PRIVATE);
        long loginTime = pref.getLong("login_time", 0);
        long currentTime = System.currentTimeMillis();

        if (loginTime > 0 && (currentTime - loginTime < DURASI_24_JAM)) {
            masukPanel();
            finish();
            return;
        }

        EditText etKey = findViewById(R.id.etKey);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvStatus = findViewById(R.id.tvStatus);

        btnLogin.setOnClickListener(v -> {
            String input = etKey.getText().toString().trim();
            if (input.equals(MASTER_KEY)) {
                pref.edit().putLong("login_time", System.currentTimeMillis()).apply();
                tvStatus.setText("Login Berhasil!");
                masukPanel();
                finish();
            } else {
                tvStatus.setText("Key Salah atau Expired!");
                Toast.makeText(this, "Key tidak valid!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void masukPanel() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())));
            Toast.makeText(this, "Kasih izin overlay dulu!", Toast.LENGTH_LONG).show();
            return;
        }
        startService(new Intent(this, PanelService.class));
    }
}
