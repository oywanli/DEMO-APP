package com.example.demoapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.dspread.xpos.CQPOSService;
import com.dspread.xpos.QPOSService;
import com.dspread.xpos.Util;
import com.example.demoapp.utils.DES;

import java.util.Hashtable;

/**
 * 密钥更新测试页：
 * setTMK  - QPOSService.setMasterKey 设置终端主密钥 TMK(明文 + checkValue)
 * SetWork - QPOSService.updateWorkKey 更新工作密钥(TPK)
 * updateIpek      - QPOSService.doUpdateIPEKOperation 更新 IPEK(逻辑取自 DeviceUpdataFragment)
 * updateMasterKey - QPOSService.setMasterKey(key, checkValue, keyIndex) 更新主密钥(逻辑取自 DeviceUpdataFragment)
 * updateWorkKey   - 3DES 加密后调用 QPOSService.updateWorkKey 更新工作密钥(逻辑取自 DeviceUpdataFragment)
 */
public class UpdatekeyActivity extends AppCompatActivity {

    private static final String TAG = "UpdatekeyActivity";

    private QPOSService instance;

    private TextView tvUpdateKeyResult;
    private EditText etTmkKey;
    private EditText etTmkCheckValue;
    private EditText etWorkKey;
    private EditText etIpekKeyIndex;
    private EditText etIpekKsn;
    private EditText etIpekKey;
    private EditText etIpekKcv;
    private EditText etUmkKey;
    private EditText etUmkCheckValue;
    private EditText etUmkKeyIndex;
    private EditText etUwkMasterKey;
    private EditText etUwkWorkKey;
    private EditText etUwkMacKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        setContentView(R.layout.activity_updatekey);

        tvUpdateKeyResult = findViewById(R.id.tv_updatekey_result);
        etTmkKey = findViewById(R.id.et_tmk_key);
        etTmkCheckValue = findViewById(R.id.et_tmk_check_value);
        etWorkKey = findViewById(R.id.et_work_key);
        etIpekKeyIndex = findViewById(R.id.et_ipek_key_index);
        etIpekKsn = findViewById(R.id.et_ipek_ksn);
        etIpekKey = findViewById(R.id.et_ipek_key);
        etIpekKcv = findViewById(R.id.et_ipek_kcv);
        etUmkKey = findViewById(R.id.et_umk_key);
        etUmkCheckValue = findViewById(R.id.et_umk_check_value);
        etUmkKeyIndex = findViewById(R.id.et_umk_key_index);
        etUwkMasterKey = findViewById(R.id.et_uwk_master_key);
        etUwkWorkKey = findViewById(R.id.et_uwk_work_key);
        etUwkMacKey = findViewById(R.id.et_uwk_mac_key);

        findViewById(R.id.btn_set_tmk).setOnClickListener(v -> setTMK());
        findViewById(R.id.btn_set_work_key).setOnClickListener(v -> setWorkKey());
        findViewById(R.id.btn_update_ipek).setOnClickListener(v -> updateIpek());
        findViewById(R.id.btn_update_master_key).setOnClickListener(v -> updateMasterKey());
        findViewById(R.id.btn_update_work_key).setOnClickListener(v -> updateWorkKey());

        initUpdateKeySDK();
    }

    private void initUpdateKeySDK() {
        instance = QPOSService.getInstance(UpdatekeyActivity.this, QPOSService.CommunicationMode.UART_SERVICE);
        instance.setContext(this);
        instance.initListener(new QPOSServiceListener());
        instance.openUart();
    }

    /** setTMK：设置终端主密钥 TMK（明文 key + checkValue） */
    private void setTMK() {
        String tmkKey = etTmkKey.getText().toString().trim();
        String tmkCheckValue = etTmkCheckValue.getText().toString().trim();
        if (tmkKey.isEmpty() || tmkCheckValue.isEmpty()) {
            Toast.makeText(this, "请输入 TMK 密钥与 checkValue", Toast.LENGTH_SHORT).show();
            return;
        }
        tvUpdateKeyResult.setText("正在设置 TMK ...");
        instance.setMasterKey(tmkKey, tmkCheckValue);
    }

    /** SetWork：更新工作密钥（TPK） */
    private void setWorkKey() {
        String workKey = etWorkKey.getText().toString().trim();
        if (workKey.isEmpty()) {
            Toast.makeText(this, "请输入工作密钥(TPK, hex)", Toast.LENGTH_SHORT).show();
            return;
        }
        tvUpdateKeyResult.setText("正在更新工作密钥 ...");
        instance.updateWorkKey(workKey);
    }

    /**
     * updateIpek：更新 IPEK
     * 逻辑复制自 DeviceUpdataFragment.onClick case R.id.update_ipek
     */
    private void updateIpek() {
        String keyIndex = etIpekKeyIndex.getText().toString().trim();
        String ksn = etIpekKsn.getText().toString().trim();
        String ipek = etIpekKey.getText().toString().trim();
        String kcv = etIpekKcv.getText().toString().trim();
        if (ksn.isEmpty() || ipek.isEmpty() || kcv.isEmpty()) {
            Toast.makeText(this, "请输入 IPEK 的 KSN/IPEK/KCV", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d(TAG, "updateIpek: keyIndex=" + keyIndex + " ksn=" + ksn + " ipek=" + ipek + " kcv=" + kcv);
        tvUpdateKeyResult.setText("正在更新 IPEK ...");
        instance.doUpdateIPEKOperation(keyIndex,
                ksn, ipek, kcv,
                ksn, ipek, kcv,
                ksn, ipek, kcv);
    }

    /**
     * updateMasterKey：设置终端主密钥 TMK（带 keyIndex）
     * 逻辑复制自 DeviceUpdataFragment.resetTMK
     */
    private void updateMasterKey() {
        String key = etUmkKey.getText().toString().trim();
        String checkValue = etUmkCheckValue.getText().toString().trim();
        String keyIndexStr = etUmkKeyIndex.getText().toString().trim();
        if (key.isEmpty() || checkValue.isEmpty()) {
            Toast.makeText(this, "请输入 updateMasterKey 的 key 与 checkValue", Toast.LENGTH_SHORT).show();
            return;
        }
        int keyIndex = 0;
        try {
            keyIndex = Integer.parseInt(keyIndexStr);
        } catch (NumberFormatException ignored) {
        }
        Log.d(TAG, "updateMasterKey: key=" + key + " checkValue=" + checkValue + " keyIndex=" + keyIndex);
        tvUpdateKeyResult.setText("正在更新 MasterKey ...");
        instance.setMasterKey(key, checkValue, keyIndex);
    }

    /**
     * updateWorkKey：3DES 加密明文工作密钥后更新
     * 逻辑复制自 DeviceUpdataFragment.onClick case R.id.update_workkey
     */
    private void updateWorkKey() {
        String masterKey = etUwkMasterKey.getText().toString().trim(); // device has already injected masterKey.
        String workKey = etUwkWorkKey.getText().toString().trim(); // own plaintext work.
        String macKey = etUwkMacKey.getText().toString().trim(); // own plaintext mac key.
        if (masterKey.isEmpty() || workKey.isEmpty()) {
            Toast.makeText(this, "请输入 updateWorkKey 的 masterKey 与 workKey", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            // Calculate ciphertext.
            byte[] bWorkKey = Util.hexStringToByteArray(workKey);
            byte[] bMasterKey = Util.hexStringToByteArray(masterKey);
            byte[] ciphertextWorkKeyBytes = DES.TriDesEncryption(bMasterKey, bWorkKey);
            String ciphertextWorkKeyStr = Util.byteArray2Hex(ciphertextWorkKeyBytes);

            byte[] bMacKey = Util.hexStringToByteArray(macKey);
            byte[] ciphertextMacKeyBytes = DES.TriDesEncryption(bMasterKey, bMacKey);
            String ciphertextMacKeyStr = Util.byteArray2Hex(ciphertextMacKeyBytes);

            Log.d(TAG, "ciphertext workkey:" + ciphertextWorkKeyStr);
            // Calculate checkValue
            byte[] bytesKeyKcv = Util.hexStringToByteArray("0000000000000000");
            byte[] workKeykcv = DES.TriDesEncryption(bWorkKey, bytesKeyKcv);
            String bKCVStr = Util.byteArray2Hex(workKeykcv);
            Log.d(TAG, "workKey kcv:" + bKCVStr);

            byte[] mackKeykcv = DES.TriDesEncryption(bMacKey, bytesKeyKcv);
            String bKCVStrMac = Util.byteArray2Hex(mackKeykcv);

            tvUpdateKeyResult.setText("正在更新 WorkKey ...\nworkKey密文:" + ciphertextWorkKeyStr
                    + "\nmacKey密文:" + ciphertextMacKeyStr
                    + "\nworkKey KCV:" + bKCVStr
                    + "\nmacKey KCV:" + bKCVStrMac);
            instance.updateWorkKey("", "",//PIN KEY
                    ciphertextWorkKeyStr, bKCVStr,  //TRACK KEY
                    "", "", //MAC KEY
                    4);
        } catch (Exception e) {
            Log.e(TAG, "updateWorkKey error", e);
            String msg = "updateWorkKey 异常: " + e.getMessage();
            tvUpdateKeyResult.setText(msg);
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.hold, R.anim.slide_down);
    }

    private class QPOSServiceListener extends CQPOSService {

        @Override
        public void onRequestQposConnected() {
            super.onRequestQposConnected();
            Log.d(TAG, "onRequestQposConnected");
            runOnUiThread(() -> tvUpdateKeyResult.setText("密钥更新状态: 设备连接成功"));
        }

        @Override
        public void onRequestQposDisconnected() {
            super.onRequestQposDisconnected();
            Log.d(TAG, "onRequestQposDisconnected");
        }

        @Override
        public void onError(QPOSService.Error errorState) {
            super.onError(errorState);
            Log.d(TAG, "onError" + errorState.toString());
            runOnUiThread(() -> tvUpdateKeyResult.setText("密钥更新状态: " + errorState.toString()));
        }

        @Override
        public void onReturnSetMasterKeyResult(boolean isSuccess) {
            super.onReturnSetMasterKeyResult(isSuccess);
            Log.d(TAG, "onReturnSetMasterKeyResult: " + isSuccess);
            String msg = "setTMK 结果: " + isSuccess;
            runOnUiThread(() -> {
                tvUpdateKeyResult.setText(msg);
                Toast.makeText(UpdatekeyActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }

        @Override
        public void onRequestUpdateWorkKeyResult(QPOSService.UpdateInformationResult result) {
            super.onRequestUpdateWorkKeyResult(result);
            Log.d(TAG, "onRequestUpdateWorkKeyResult: " + result);
            String msg = "SetWork 结果: " + result;
            runOnUiThread(() -> {
                tvUpdateKeyResult.setText(msg);
                Toast.makeText(UpdatekeyActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }

        @Override
        public void onRequestUpdateWorkKeyResult(QPOSService.UpdateInformationResult result, Hashtable<String, String> checkValue) {
            super.onRequestUpdateWorkKeyResult(result, checkValue);
            Log.d(TAG, "onRequestUpdateWorkKeyResult with checkValue: " + result + " checkValue: " + checkValue);
            String msg;
            if (result == QPOSService.UpdateInformationResult.UPDATE_SUCCESS) {
                msg = "updateWorkKey 结果: UPDATE_SUCCESS";
            } else if (result == QPOSService.UpdateInformationResult.UPDATE_FAIL) {
                msg = "updateWorkKey 结果: UPDATE_FAIL";
            } else if (result == QPOSService.UpdateInformationResult.UPDATE_PACKET_VEFIRY_ERROR) {
                msg = "updateWorkKey 结果: UPDATE_PACKET_VEFIRY_ERROR";
            } else if (result == QPOSService.UpdateInformationResult.UPDATE_PACKET_LEN_ERROR) {
                msg = "updateWorkKey 结果: UPDATE_PACKET_LEN_ERROR";
            } else {
                msg = "updateWorkKey 结果: " + result;
            }
            msg = msg + " Kcv is: " + checkValue;
            String finalMsg = msg;
            runOnUiThread(() -> {
                tvUpdateKeyResult.setText(finalMsg);
                Toast.makeText(UpdatekeyActivity.this, finalMsg, Toast.LENGTH_LONG).show();
            });
        }

        @Override
        public void onReturnUpdateIPEKResult(boolean arg0) {
            super.onReturnUpdateIPEKResult(arg0);
            Log.d(TAG, "onReturnUpdateIPEKResult: " + arg0);
            String msg = "Update IPEK is " + arg0;
            runOnUiThread(() -> {
                tvUpdateKeyResult.setText(msg);
                Toast.makeText(UpdatekeyActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }

        @Override
        public void onReturnSetMasterKeyResult(boolean isSuccess, Hashtable<String, String> result) {
            super.onReturnSetMasterKeyResult(isSuccess, result);
            Log.d(TAG, "onReturnSetMasterKeyResult with checkValue: " + isSuccess + " result: " + result);
            String msg = "updateMasterKey 结果: " + isSuccess + ", kcv is: " + result;
            runOnUiThread(() -> {
                tvUpdateKeyResult.setText(msg);
                Toast.makeText(UpdatekeyActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }
    }
}
