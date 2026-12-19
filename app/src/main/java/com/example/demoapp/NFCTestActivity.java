package com.example.demoapp;

import androidx.appcompat.app.AppCompatActivity;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.dspread.xpos.CQPOSService;
import com.dspread.xpos.QPOSService;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Hashtable;

public class NFCTestActivity extends AppCompatActivity {

    private QPOSService instance;
    private TextView tvNfcCallbackResult;
    private EditText etNtagMessage;
    private NdefMessage ndefMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        setContentView(R.layout.activity_nfc_test);
        tvNfcCallbackResult = findViewById(R.id.tv_nfc_callback_result);
        etNtagMessage = findViewById(R.id.et_ntag_message);

        try {
            ndefMessage = new NdefMessage(NdefRecord.createUri(etNtagMessage.getText().toString().trim()));
        } catch (Exception e) {
            Log.e("NFCTestActivity", "updateNdefTag failed: invalid ndefString, " + e.getMessage());
            return;
        }
        findViewById(R.id.button_init_nfc).setOnClickListener(v ->

                  instance.startNFCTagEmulation(ndefMessage,60));


        findViewById(R.id.button_send_nfc_msg).setOnClickListener(v -> {
           // String ndefString = etNtagMessage.getText().toString().trim();
            ndefMessage = new NdefMessage(NdefRecord.createUri(etNtagMessage.getText().toString().trim()));
            instance.updateNdefTag(ndefMessage, 60);
            //Test only
        });
        findViewById(R.id.button_read_ndef).setOnClickListener(v ->
                instance.readNDEFMessage());


        findViewById(R.id.button_close_nfc).setOnClickListener(v ->
                  instance.stopNFCTagEmulation(60)
                //instance.readNDEFMessage()

        );
        initNfcTestSDK();
    }

    private void initNfcTestSDK() {
        instance = QPOSService.getInstance(NFCTestActivity.this, QPOSService.CommunicationMode.UART_SERVICE);
        QPOSServiceListener listener = new QPOSServiceListener();
        instance.setContext(this);
        instance.initListener(listener);
        instance.openUart();
    }

    @Override

    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.hold, R.anim.slide_down);
    }

    private class QPOSServiceListener extends CQPOSService {

        @Override
        public void onReturnNFCApduResult(boolean result, String apdu, int apduLen) {
            super.onReturnNFCApduResult(result, apdu, apduLen);
            Log.d("NFCTestActivity", "onReturnNFCApduResult result:" + result + " apdu:" + apdu);
        }

        @Override
        public void onReturnPowerOnNFCResult(boolean result, QPOSService.CardsType cardType, String atr, int atrLen) {
            super.onReturnPowerOnNFCResult(result, cardType, atr, atrLen);
            Log.d("NFCTestActivity", "onReturnPowerOnNFCResult result:" + result + " cardType:" + cardType + " atr:" + atr);
        }

        @Override
        public void onDeactivateMifareCardResult(boolean result) {
            super.onDeactivateMifareCardResult(result);
            Log.d("NFCTestActivity", "onDeactivateMifareCardResult");
            runOnUiThread(() -> Toast.makeText(NFCTestActivity.this, "Deactivate Mifare Card Result: " + result, Toast.LENGTH_SHORT).show());
        }

        @Override
        public void onActivateMifareCardResult(Hashtable<String, String> cardData) {
            super.onActivateMifareCardResult(cardData);
            Log.d("NFCTestActivity", "onActivateMifareCardResult" + cardData.toString());
            runOnUiThread(() -> Toast.makeText(NFCTestActivity.this, "Activate Mifare Card Result: " + cardData.toString(), Toast.LENGTH_SHORT).show());
        }

        @Override
        public void onReadULNdefCardData(boolean flag, byte[] result) {
            super.onReadULNdefCardData(flag, result);
            Log.d("NFCTestActivity", "onReadULNdefCardData flag:" + flag);
            if (flag) {
                String ndefString = new String(result, StandardCharsets.UTF_8);
                Log.d("NFCTestActivity", "ndefString: " + ndefString);
                runOnUiThread(() -> Toast.makeText(NFCTestActivity.this, "NDEF String: " + ndefString, Toast.LENGTH_SHORT).show());
            }
        }

        @Override
        public void onWriteULNdefCardData(boolean result) {
            super.onWriteULNdefCardData(result);
            Log.d("NFCTestActivity", "onWriteULNdefCardData");
            if (result) {
                runOnUiThread(() -> Toast.makeText(NFCTestActivity.this, "写入NDEF成功", Toast.LENGTH_SHORT).show());
            } else {
                runOnUiThread(() -> Toast.makeText(NFCTestActivity.this, "写入NDEF失败", Toast.LENGTH_SHORT).show());
            }
        }


        @Override
        public void onRequestQposConnected() {
            super.onRequestQposConnected();
            Log.d("NFCTestActivity", "onRequestQposConnected");
            runOnUiThread(() -> tvNfcCallbackResult.setText("NFC测试状态: 设备连接成功"));
        }

        @Override
        public void onRequestQposDisconnected() {
            super.onRequestQposDisconnected();
            Log.d("NFCTestActivity", "onRequestQposDisconnected");
        }

        @Override
        public void onError(QPOSService.Error errorState) {
            super.onError(errorState);
            Log.d("NFCTestActivity", "onError" + errorState.toString());

            runOnUiThread(() -> {
                tvNfcCallbackResult.setText("NFC测试状态: " + errorState.toString());
            });
        }

        @Override
        public void onReturnStartNFCTagEmulationResult(boolean result, String data) {
            Log.d("NFCTestActivity", "onReturnInitNFCEmulationCardResult: " + result + " " + data);
            String msg = "初始化NFC模拟卡: " + result + "\n数据: " + data;
            runOnUiThread(() -> {
                tvNfcCallbackResult.setText(msg);
                Toast.makeText(NFCTestActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }

        @Override
        public void onReturnUpdateNdefUrlResult(boolean result, String data) {

            Log.d("NFCTestActivity", "onReturnsendNFCEmulationCardMessageResult: " + result + " " + data);
            String msg = "发送NFC模拟卡消息: " + result + "\n数据: " + data;
            runOnUiThread(() -> {
                tvNfcCallbackResult.setText(msg);
                Toast.makeText(NFCTestActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }

        @Override
        public void onReturnStopNFCTagEmulationResult(boolean result, String data) {
            super.onReturnStopNFCTagEmulationResult(result, data);
            Log.d("NFCTestActivity", "onReturnCloseNFCEmulationCardResult: " + result + " " + data);
            String msg = "关闭NFC模拟卡: " + result + "\n数据: " + data;
            runOnUiThread(() -> {
                tvNfcCallbackResult.setText(msg);
                Toast.makeText(NFCTestActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }

    }
}
