package com.example.demoapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;

import android.widget.Toast;

import com.dspread.apm.device.IDeviceManager;

public class OtherActivity extends AppCompatActivity {
    private static final int REQUEST_READ_PHONE_STATE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       // getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        setContentView(R.layout.activity_other);

        Button btnHideNavBar = findViewById(R.id.btnHideNavBar);
        Button btnConfigApn = findViewById(R.id.btnConfigApn);
        Button btnHideStatusBar = findViewById(R.id.btnHideStatusBar);
        Button btnGetSerialNumber = findViewById(R.id.btnGetSerialNumber);
        Button btnGetImei = findViewById(R.id.btnGetImei);
        Button btnGetSimSerialNumber = findViewById(R.id.btnGetSimSerialNumber);

        btnHideNavBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideNavigationBar(true);
            }
        });

        btnConfigApn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                configApn();
            }
        });

        btnHideStatusBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideStatusBar();
                Toast.makeText(OtherActivity.this, "状态栏已隐藏", Toast.LENGTH_SHORT).show();
            }
        });

        btnGetSerialNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSerialNumber();
            }
        });

        btnGetImei.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getImei();
            }
        });

        btnGetSimSerialNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSimSerialNumber();
            }
        });

        initService();
    }

    private void initService() {
        Intent intent = new Intent();
        //intent.setAction("com.dspread.apms.system.DeviceManagerService");
        //intent.setPackage("");
        intent.setComponent(new ComponentName("com.dspread.apms", "com.dspread.apms.system.DeviceManagerService"));
        try {
            boolean b = OtherActivity.this.bindService(intent, conn, Context.BIND_AUTO_CREATE);

            if (b) {
                Log.d("OtherActivity", "bindService success");
            } else {
                Log.d("OtherActivity", "bindService fail");
            }
        } catch (SecurityException e) {
        }


    }


    private IDeviceManager deviceManager;
    private ServiceConnection conn = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            deviceManager = IDeviceManager.Stub.asInterface(service);
            String subscriberId = null;
            try {
                subscriberId = deviceManager.getSubscriberId(0);
                String simSerialNumber = deviceManager.getSimSerialNumber();
                Log.d("OtherActivity", "simSerialNumber:" + simSerialNumber);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

            Log.d("OtherActivity", "onServiceConnected" + subscriberId);
            //deviceManager.getSerialNumber();
            // String serialNumber =deviceManager.getSerialNumber();
            // Log.d("OtherActivity", "onServiceConnected"+serialNumber);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {

        }
    };


    private void hideNavigationBar(boolean isHideNavBar) {
        View decorView = getWindow().getDecorView();
        int uiOptions;
        if (isHideNavBar) {
            // 隐藏导航栏（沉浸式粘性模式）
            uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
            Toast.makeText(this, "Navigation bar is hidden", Toast.LENGTH_SHORT).show();
        } else {
            // 显示导航栏（清除所有隐藏相关的标志位）
            uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
            Toast.makeText(this, "Navigation bar is shown", Toast.LENGTH_SHORT).show();
        }

        decorView.setSystemUiVisibility(uiOptions);
        //applyFullscreen(this);
        //setFullscreen(this);

    }

/*    public static void applyFullscreen(@NonNull AppCompatActivity activity) {
        Window window = activity.getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(android.graphics.Color.TRANSPARENT);
        window.setNavigationBarColor(android.graphics.Color.BLACK);

        View decorView = window.getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        );
    }*/



    public static void applyFullscreen(Activity activity) {
        Window window = activity.getWindow();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);

            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars()
                        | WindowInsets.Type.navigationBars());

                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }

            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
        } else {
            window.setFlags(
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);

            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }


    public static void setFullscreen(@NonNull Activity activity) {
        Window window = activity.getWindow();

        // 对于 Android 5.0 及以上，设置状态栏和导航栏透明/黑色
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(android.graphics.Color.TRANSPARENT);
            window.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        }

        View decorView = window.getDecorView();

        // 对于 Android 11 (API 30) 及以上，推荐使用新的 WindowInsetsController API
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            decorView.getWindowInsetsController().hide(
                    android.view.WindowInsets.Type.statusBars()
                            | android.view.WindowInsets.Type.navigationBars()
            );
            decorView.getWindowInsetsController().setSystemBarsBehavior(
                    android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        } else {
            // Android 10 及以下使用旧 API
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION    // 隐藏导航栏
                            | View.SYSTEM_UI_FLAG_FULLSCREEN         // 隐藏状态栏
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY   // 沉浸式粘性模式
            );
        }
    }

    private void configApn() {
        try {
            //Intent intent = new Intent(Settings.ACTION_APN_SETTINGS);
            Intent intent = new Intent(Settings.ACTION_WIRELESS_SETTINGS);
            startActivity(intent);
            Toast.makeText(this, "APN设置已打开", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            try {
                Intent intent = new Intent();
                intent.setClassName("com.android.settings", "com.android.settings.Settings$ApnSettingsActivity");
                startActivity(intent);
            } catch (Exception ex) {
                Toast.makeText(this, "无法打开APN设置", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void hideStatusBar() {
        applyFullscreen(this);
    }

    private void getSerialNumber() {
        String serial = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
                serial = Build.getSerial();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_PHONE_STATE}, REQUEST_READ_PHONE_STATE);
                return;
            }
        } else {
            serial = Build.SERIAL;
        }
        Toast.makeText(this, "SerialNumber: " + (serial != null ? serial : "N/A"), Toast.LENGTH_LONG).show();
    }

    private void getImei() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_PHONE_STATE}, REQUEST_READ_PHONE_STATE);
            return;
        }


        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        Toast.makeText(this, "AndroidId: " + (androidId != null ? androidId : "N/A"), Toast.LENGTH_LONG).show();

        TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        String imei = null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                imei = tm.getImei();
                if (imei == null) {
                    imei = tm.getMeid();
                }
            } else {
                imei = tm.getDeviceId();
            }
        } catch (SecurityException e) {
            e.printStackTrace();
            imei = "无权限获取";
        }
        Toast.makeText(this, "IMEI: " + (imei != null ? imei : "N/A"), Toast.LENGTH_LONG).show();
    }

    private void getSimSerialNumber() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_PHONE_STATE}, REQUEST_READ_PHONE_STATE);
            return;
        }

        TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        String simSerial = tm.getSimSerialNumber();
        Toast.makeText(this, "SimSerialNumber: " + (simSerial != null ? simSerial : "N/A"), Toast.LENGTH_LONG).show();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.hold, R.anim.slide_down);
    }
}
