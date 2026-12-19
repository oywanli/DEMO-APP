package com.example.demoapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.action.printerservice.PrintStyle;
import com.action.printerservice.barcode.Barcode1D;
import com.dspread.print.device.PrintListener;
import com.dspread.print.device.PrinterDevice;
import com.dspread.print.device.PrinterInitListener;
import com.dspread.print.device.PrinterManager;
import com.dspread.print.device.bean.PrintLineStyle;
import com.dspread.print.widget.PrintLine;

public class PrintTestActivity extends AppCompatActivity {

    private PrinterDevice mPrinter;
    private TextView tvPrintStatus;
    private boolean mIsConnected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        setContentView(R.layout.activity_print_test);
        tvPrintStatus = findViewById(R.id.tv_print_status);

        initPrinter();

        Button btnPrint = findViewById(R.id.button_print);
        btnPrint.setOnClickListener(v -> startPrint());
    }

    private void initPrinter() {
        Log.d("PrintTestActivity", "initPrinter");
        mPrinter = PrinterManager.getInstance().getPrinter();
        mPrinter.initPrinter(PrintTestActivity.this, new PrinterInitListener() {
            @Override
            public void connected() {
                mIsConnected = true;
                runOnUiThread(() -> tvPrintStatus.setText("打印机状态: 已连接"));
            }

            @Override
            public void disconnected() {
                mIsConnected = false;
                runOnUiThread(() -> tvPrintStatus.setText("打印机状态: 未连接"));
            }
        });
        MyPrinterListener myPrinterListener = new MyPrinterListener();
        mPrinter.setPrintListener(myPrinterListener);
    }

    private void startPrint() {
        if (mPrinter == null || !mIsConnected) {
            Toast.makeText(PrintTestActivity.this, "打印机未连接，请稍后重试", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Drawable drawable = ContextCompat.getDrawable(getApplicationContext(), R.drawable.jamii_yellow_top);
            Bitmap bitmap = drawableToBitmap(drawable);
            // mPrinter.setCustomFontType(PrinterDevice.FontType.DEFAULT);
            //mPrinter.setCustomFontType(PrinterDevice.FontType.FARSI);
            mPrinter.addBitmap(bitmap, PrintLine.CENTER);

           // Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.pdspread25);
           // mPrinter.addBitmap(bitmap, PrintLine.CENTER);
            mPrinter.addText("sssssStartssssssssssss");
            mPrinter.addText("99999999999999999999999999");
            mPrinter.addText("sssssssssssssssssss");
            mPrinter.addText("1XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX");
            mPrinter.addText("777777777777777777");
            mPrinter.addText("sssssssssssssssssss");
            mPrinter.addText("xxxxxxxxxxxxxxxxxxxxxxxxxx");
            mPrinter.addText("33333333333333333333333333333333");
            mPrinter.addText("sssssssssssssssssss");
            mPrinter.addTexts(new String[]{"2014/12/07 16:12:17", ""}, new int[]{5, 5}, new int[]{PrintStyle.Alignment.NORMAL, PrintStyle.Alignment.CENTER});
            mPrinter.addTexts(new String[]{"AMOUNT:", ""}, new int[]{5, 5}, new int[]{PrintStyle.Alignment.NORMAL, PrintStyle.Alignment.CENTER});
            mPrinter.addText("RMB:249.00");
            mPrinter.addPrintLintStyle(new PrintLineStyle(PrintStyle.FontStyle.NORMAL, PrintLine.CENTER, 12));
            mPrinter.addText("- - - - - - - - - - - - - -");
            mPrinter.addText("Please scan the QRCode for getting more information: ");
            mPrinter.addBarCode(PrintTestActivity.this, Barcode1D.CODE_128.name(), 400, 100, "123456", PrintLine.CENTER);
            mPrinter.addText("Please scan the QRCode for getting more information:");
            mPrinter.addText("xxxxxx End xxxx");
            //mPrinter.setFooter(100);
            mPrinter.print(PrintTestActivity.this);
           // Bitmap receiptBitmap = mPrinter.getReceiptBitmap();
           // mPrinter.printBitmap(PrintTestActivity.this, receiptBitmap);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    public static Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable == null) return null;

        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }

        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();

        // 设置默认大小
        width = width > 0 ? width : 100;
        height = height > 0 ? height : 100;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        // 设置画布背景为白色，避免透明背景导致的显示问题
        canvas.drawColor(Color.WHITE);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);

        return bitmap;
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.hold, R.anim.slide_down);
    }

    @Override
    protected void onStop() {
        super.onStop();
        mPrinter.close();
    }

    class MyPrinterListener implements PrintListener {

        @Override
        public void printResult(boolean b, String s, PrinterDevice.ResultType resultType) {
            runOnUiThread(() -> Toast.makeText(PrintTestActivity.this,
                    "打印结果: " + b + " " + s, Toast.LENGTH_SHORT).show());
           // mPrinter.close();
        }
    }
}
