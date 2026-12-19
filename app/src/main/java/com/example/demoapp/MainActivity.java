package com.example.demoapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       // getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        setContentView(R.layout.activity_main);

        Button btnJump = findViewById(R.id.btnJump);
        btnJump.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, OtherActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.hold);
            }
        });

        Button btnJumpToPayment = findViewById(R.id.btnJumpToPayment);
        btnJumpToPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, PaymentActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.hold);
            }
        });

        Button btnJumpToNfcTest = findViewById(R.id.btnJumpToNfcTest);
        btnJumpToNfcTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, NFCTestActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.hold);
            }
        });

        Button btnJumpToCATest = findViewById(R.id.btnJumpToCATest);
        btnJumpToCATest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CATestActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.hold);
            }
        });

        Button btnJumpToPrintTest = findViewById(R.id.btnJumpToPrintTest);
        btnJumpToPrintTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, PrintTestActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.hold);
            }
        });

        findViewById(R.id.btnJumpToPosInfo).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, PosInfoActivity.class));
            overridePendingTransition(R.anim.slide_up, R.anim.hold);
        });

        Button btnJumpToUpdateKey = findViewById(R.id.btnJumpToUpdateKey);
        btnJumpToUpdateKey.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, UpdatekeyActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_up, R.anim.hold);
            }
        });
    }
}
