package com.example.demoapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.widget.TextView;

import com.dspread.xpos.CQPOSService;
import com.dspread.xpos.QPOSService;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Hashtable;
import java.util.List;

public class PaymentActivity extends AppCompatActivity {

    private QPOSService instance;
    private long tradeStartTime;
    private long doTradeStartTime;
    private TextView tvTradeToSearchTime;
    private TextView tvSearchToNfcTime;
    private TextView tvNfcTime;
    private TextView tvIccTime;
    private TextView tvTradeStatus;
    private TextView tvTradeResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        setContentView(R.layout.activity_payment);
        tvNfcTime = findViewById(R.id.tv_nfc_time);
        tvTradeToSearchTime = findViewById(R.id.tv_trade_to_search_time);
        tvSearchToNfcTime = findViewById(R.id.tv_search_to_nfc_time);
        tvIccTime = findViewById(R.id.tv_icc_time);
        tvTradeStatus = findViewById(R.id.tv_trade_status);
        tvTradeResult = findViewById(R.id.tv_trade_result);
        findViewById(R.id.button_trade).setOnClickListener(v -> {
            // 交易开始时间：点击按钮即开始计时，tv_nfc_time 统计两阶段总耗时
            tradeStartTime = System.currentTimeMillis();
            instance.setPinPadType(QPOSService.PinPadType.INTERNAL, 4, 6, false);
            instance.setCardTradeMode(QPOSService.CardTradeMode.SWIPE_TAP_INSERT_CARD);
            instance.setAmount("100", "", String.valueOf("156"), QPOSService.TransactionType.GOODS);
            instance.setFormatId(QPOSService.FORMATID.DUKPT);
            //1、点击button_trade 按钮到 调取 API instance.doTrade(30);是开始交易到寻卡时间，添加新textview 显示这个耗时总时间
            long toSearchElapsed = System.currentTimeMillis() - tradeStartTime;
            tvTradeToSearchTime.setText("开始交易到寻卡耗时: " + toSearchElapsed + " ms");
            doTradeStartTime = System.currentTimeMillis();
            instance.doTrade(30); // 开始交易
            //2、从instance.doTrade(30); 开始 到 回调 onDoTradeResult 完成 是开始寻卡到NFC 交易完成时间，添加新textview 显示这个耗时总时间
            //3、 tv_nfc_time 显示从开始交易到NFC交易完成的总时间（阶段1 + 阶段2 耗时之和）
        });
        initTradeSDK();
    }

    private void initTradeSDK() {
        instance = QPOSService.getInstance(PaymentActivity.this, QPOSService.CommunicationMode.UART_SERVICE);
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


    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        Log.d("PaymentActivity", "onUserLeaveHint");
    }

    private class QPOSServiceListener extends CQPOSService {

        @Override
        public void onRequestSelectEmvApp(ArrayList<String> appList) {
            super.onRequestSelectEmvApp(appList);
            Log.d("PaymentActivity", "onRequestSelectEmvApp: " + appList.toString());
        }

        @Override
        public void onRequestQposConnected() {
            super.onRequestQposConnected();
            Log.d("PaymentActivity", "onRequestQposConnected");
            runOnUiThread(() -> tvTradeStatus.setText("交易状态: 设备连接成功"));
        }

        @Override
        public void onRequestSetAmount() {
            super.onRequestSetAmount();
            Log.d("PaymentActivity", "onRequestSetAmount");
        }

        @Override
        public void onRequestTime() {
            super.onRequestTime();

            String terminalTime = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
            Log.d("PaymentActivity", "terminalTime: " + terminalTime);
            instance.sendTime(terminalTime);
        }


        @Override
        public void onDoTradeResult(QPOSService.DoTradeResult result, Hashtable<String, String> decodeData) {
            super.onDoTradeResult(result, decodeData);
            Log.d("PaymentActivity", "onDoTradeResult" + decodeData.toString());
            Log.d("PaymentActivity", "onDoTradeResult" + result.toString());
            //  非接交易完成
            long nfcElapsed = System.currentTimeMillis() - tradeStartTime;
            //  寻卡到NFC交易完成耗时
            long searchToNfcElapsed = System.currentTimeMillis() - doTradeStartTime;
            //  开始交易到寻卡耗时（阶段1）
            long tradeToSearchElapsed = doTradeStartTime - tradeStartTime;
            runOnUiThread(() -> {
                tvNfcTime.setText("NFC 交易时间: " + nfcElapsed + " ms");
                tvTradeToSearchTime.setText("开始交易到寻卡耗时: " + tradeToSearchElapsed + " ms");
                tvSearchToNfcTime.setText("寻卡到NFC交易完成耗时: " + searchToNfcElapsed + " ms");
                tvTradeStatus.setText("交易状态: NFC 交易成功");
            });
            Log.d("PaymentActivity", "NFC交易耗时(两阶段之和): " + nfcElapsed + " ms");

            if (result == QPOSService.DoTradeResult.ICC) {
                instance.doEmvApp(QPOSService.EmvOption.START); // 开始ICC接触交易
            } else if (result == QPOSService.DoTradeResult.NFC_ONLINE || result == QPOSService.DoTradeResult.NFC_OFFLINE) {
                Hashtable<String, String> nfcBatchData = instance.getNFCBatchData();// 获取NFC批量数据
                final String tlv = nfcBatchData.get("tlv");
                Log.d("PaymentActivity", "tlv: " + tlv);
                //显示NFC交易结果数据
                runOnUiThread(() -> {
                    tvTradeStatus.setText("交易状态: NFC 交易成功");
                    tvTradeResult.setText("NFC 交易结果: " + tlv);
                });
            } else if (result == QPOSService.DoTradeResult.MCR) {
                Log.d("PaymentActivity", "MCR");
                //显示MCR交易结果数据 decodeData
                runOnUiThread(() -> tvTradeResult.setText("MCR 交易结果: " + decodeData.toString()));
                runOnUiThread(() -> tvTradeStatus.setText("交易状态: MCR 交易成功"));
            }
        }

        @Override
        public void onRequestTransactionResult(QPOSService.TransactionResult transactionResult) {
            super.onRequestTransactionResult(transactionResult);
            Log.d("PaymentActivity", "onRequestTransactionResult");
        }




        @Override
        public void onRequestQposDisconnected() {
            super.onRequestQposDisconnected();
            Log.d("PaymentActivity", "onRequestQposDisconnected");
        }

        @Override
        public void onRequestOnlineProcess(String tlv) {
            super.onRequestOnlineProcess(tlv);

            //显示icc交易结果数据
            Log.d("PaymentActivity", "onRequestOnlineProcess tlv: " + tlv);
            // icc 交易完成
            long iccElapsed = System.currentTimeMillis() - tradeStartTime;
            final String iccTlv = tlv;
            runOnUiThread(() -> {
                tvIccTime.setText("ICC 交易时间: " + iccElapsed + " ms");
                tvTradeStatus.setText("交易状态: ICC 接触交易成功");
                tvTradeResult.setText("ICC 交易结果: " + iccTlv);
            });
            Log.d("PaymentActivity", "ICC交易耗时: " + iccElapsed + " ms");
            instance.sendOnlineProcessResult("8A023030");
        }

        @Override
        public void onQposRequestPinResult(List<String> dataList, int offlineTime) {
            super.onQposRequestPinResult(dataList, offlineTime);
            Log.d("PaymentActivity", "onQposRequestPinResult");
        }

        @Override
        public void onReturnGetPinInputResult(int num, QPOSService.PinError error, int minLen, int maxLen) {
            super.onReturnGetPinInputResult(num, error, minLen, maxLen);
            Log.d("PaymentActivity", "onReturnGetPinInputResult");
        }

        @Override
        public void onRequestDisplay(QPOSService.Display displayMsg) {
            super.onRequestDisplay(displayMsg);
            Log.d("PaymentActivity", "onRequestDisplay: " + displayMsg.toString());
            runOnUiThread(() -> tvTradeStatus.setText("交易状态: " + displayMsg.toString()));
        }

        @Override
        public void onError(QPOSService.Error errorState) {
            super.onError(errorState);
            Log.d("PaymentActivity", "onError" + errorState.toString());

            runOnUiThread(() -> {
                tvTradeStatus.setText("交易状态: " + errorState.toString());
            });
        }

    }
}
