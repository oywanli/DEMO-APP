package com.example.demoapp;

import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class SystemBarUtil {

    /**
     * 隐藏状态栏，消除顶部黑色条。
     * 该定制 ROM(D35 POS)系统层将状态栏锁定为黑色，应用层 setStatusBarColor(TRANSPARENT) 无效，
     * 必须采用三层叠加策略强制隐藏状态栏：
     * 1. 窗口级 FLAG_FULLSCREEN + FLAG_LAYOUT_NO_LIMITS（系统层兜底）
     * 2. 视图级 FULLSCREEN | IMMERSIVE_STICKY | LAYOUT_FULLSCREEN（低版本主路径）
     * 3. Android 11+ WindowInsetsControllerCompat 新 API（兼容仅响应 insets 的 ROM）
     */
    public static void hideStatusBar(AppCompatActivity activity) {
        Window window = activity.getWindow();
        View decorView = window.getDecorView();

        // 窗口级全屏标志：系统层兜底隐藏状态栏
        window.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

        // 视图级标志：低版本主路径
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        // Android 11+：补充新 API 兼容仅响应 insets 的 ROM
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, decorView);
            if (controller != null) {
                controller.hide(WindowInsetsCompat.Type.statusBars());
            }
        }
    }
}
