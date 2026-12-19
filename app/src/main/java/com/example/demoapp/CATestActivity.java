package com.example.demoapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.dspread.xpos.CQPOSService;
import com.dspread.xpos.QPOSService;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CATestActivity extends AppCompatActivity {

    // 验签原始数据(hex)，签名算法 PKCS1_HASH_SHA256
    private static final String ORIGINAL_DATA_HEX =
            "0004112233440161004020230706023500112233445566778899AABBCCDDEEFF00112233445566778899AABBCCDDEEFF";

    // 保存设备证书时使用的默认证书数据(hex DER)
    private static final String DEFAULT_CERT_HEX =
            "308202DB308201C3A00302010202022001300D06092A864886F70D01010B050030423126302406035504030C1D535020446576696365204964656E74697479205445535420537562434131183016060355040A0C0F4C6F63616C2054657374204F6E6C79301E170D3236313132343036353231325A170D3336313132313036353231325A3041311D301B06035504030C1430313631303034303230323330373036303233353120301E060355040A0C17535020446576696365204964656E74697479205445535430819F300D06092A864886F70D010101050003818D00308189028181008707BACA339CA4C202017A4E0B97FA44FBCD8628018CBEE5791C4AEDAF12CD41AFF0F1B5B0E07C3D629DF86E9B977BD14E37562C28A670CFE7BB4F9AA8191D29060283BDD8E8451D1C0197A5CEF0E2254496E990336F44E5D300E5511D0CE5543541D326EBFF4AD79CFAA8414E4EB7F8CC23D599B0865DAF9F7C4A11930F2BD90203010001A360305E300C0603551D130101FF04023000300E0603551D0F0101FF040403020780301D0603551D0E041604146B395F40BCF7AB12D8A089DC76388AB1E581F767301F0603551D230418301680145886B9EECA36C2580C2B16CC05A4EF7AC5645996300D06092A864886F70D01010B050003820101006FB186A8F40B96EE8F1FBBA0750BA7204F3456FE7F7EA079938456744AE3CDDAF3BDDEF3CD99ECA44EF075D4B57A4B0AEE0AAD3C026E14F3819BE0BAD78FD86A1690BAB332FA8A4655964BFF8070AB7460A84C53860F4B8F8EFBD5F54FF14D864A981EC1E9A0D8F45F931E2DC025A6970E3B1A01D48EE96FF998DF95923F067D42B18E09EAD66AB44E310F257E85B97CF4F41309C01E658D1E5262F231BBBBADBB720E7ACDD1D7B7A6067A6301A5640BF0D986098D2FE235A8318F2D60F8A799D86396C67483FEB6BF560F2168F024FE7411D8EB92E7671DDD2F598F735CD0C355C4EB1F7F6A05657184728F3134B8DE808F33637E48C3B5B9740A76BA2821C4";

    private QPOSService instance;
    private TextView tvCaCallbackResult;
    private EditText etCaCertInput;
    // 回调保存的设备证书与签名数据
    private volatile String deviceCertificates;
    private volatile String deviceDataSignature;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        setContentView(R.layout.activity_ca_test);
        tvCaCallbackResult = findViewById(R.id.tv_ca_callback_result);
        etCaCertInput = findViewById(R.id.et_ca_cert_input);

        findViewById(R.id.button_get_device_cert_signature).setOnClickListener(v -> {
            // get the signature data and device certificate; pass PKCS1_HASH_SHA256 as hashType
            instance.getDeviceCertAndSignature(ORIGINAL_DATA_HEX, QPOSService.HashType.PKCS1_HASH_SHA256);
        });

        findViewById(R.id.button_save_device_cert).setOnClickListener(v -> {
            String data = etCaCertInput.getText().toString().trim();
            if (data.isEmpty()) {
                data = DEFAULT_CERT_HEX;
            }
            // 保存设备证书
            instance.saveDeviceCert(data);
        });

        findViewById(R.id.button_verify_signature).setOnClickListener(v -> verifyDeviceSignature());
        initCaTestSDK();
    }

    private void initCaTestSDK() {
        instance = QPOSService.getInstance(CATestActivity.this, QPOSService.CommunicationMode.UART_SERVICE);
        //mposService = MPOSService.getInstance(CATestActivity.this, QPOSService.CommunicationMode.UART_SERVICE);
        QPOSServiceListener listener = new QPOSServiceListener();
        instance.setContext(this);
        instance.initListener(listener);
        instance.openUart();

    }

    /**
     * 验签流程：
     * 1. 使用工程 test-subca-cert.pem 的 CA 公钥验证 certificates 数据，取出设备公钥
     * 2. 使用设备公钥验签 dataSignature（SHA256withRSA），输出原始数据
     */
    private void verifyDeviceSignature() {
        new Thread(() -> {
            StringBuilder result = new StringBuilder();
            try {
                // 步骤1：解析 CA 证书（test-subca-cert.pem）
                X509Certificate caCert = parseCaCertificate();
                // 解析 certificates 数据（支持 PEM / hex DER / Base64 DER 格式）
                List<X509Certificate> certChain = parseCertificates(deviceCertificates);
                if (certChain.isEmpty()) {
                    throw new Exception("certificates 未解析到证书");
                }
                X509Certificate deviceCert = certChain.get(0);
                // 使用 CA 公钥验证设备证书，验证通过后取出设备公钥
                deviceCert.verify(caCert.getPublicKey());
                PublicKey devicePublicKey = deviceCert.getPublicKey();
                result.append("步骤1 证书验证: 通过\n");
                result.append("设备证书 Subject: ").append(deviceCert.getSubjectDN()).append("\n");
                result.append("设备公钥算法: ").append(devicePublicKey.getAlgorithm()).append("\n");
/*
                // 步骤2：使用设备公钥验签 dataSignature，签名算法 SHA256withRSA
                byte[] originalData = hexToBytes(ORIGINAL_DATA_HEX);
                byte[] signatureBytes = decodeSignatureData(deviceDataSignature);
                Log.d("CATestActivity", "originalData length: " + originalData.length + " signatureBytes length: " + signatureBytes.length);
                Signature signature = Signature.getInstance("SHA256withRSA");
                signature.initVerify(devicePublicKey);
                signature.update(originalData);
                boolean verified = signature.verify(signatureBytes);
                result.append("步骤2 签名验证: ").append(verified ? "通过" : "失败").append("\n");
                result.append("原始数据(hex):\n").append(ORIGINAL_DATA_HEX).append("\n")*/;
            } catch (Exception e) {
                Log.e("CATestActivity", "verifyDeviceSignature error", e);
                result.append("验签失败: ").append(e.getMessage());
            }
            String msg = result.toString();
            Log.d("CATestActivity", "验签结果:\n" + msg);
            runOnUiThread(() -> {
                tvCaCallbackResult.setText(msg);
                Toast.makeText(CATestActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }).start();
    }

    /**
     * 从 assets/test-subca-cert.pem 读取 CA 证书
     */
    private X509Certificate parseCaCertificate() throws Exception {
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        try (InputStream in = getAssets().open("test-subca-cert.pem")) {
            return (X509Certificate) cf.generateCertificate(in);
        }
    }

    /**
     * 解析 certificates 数据（支持 PEM / hex DER / Base64 DER 格式），返回证书链
     */
    private List<X509Certificate> parseCertificates(String certData) throws Exception {
        if (certData == null || certData.isEmpty()) {
            throw new Exception("certificates 为空，请先点击获取设备证书和签名按钮");
        }
        byte[] certBytes;
        if (certData.contains("-----BEGIN")) {
            certBytes = certData.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        } else if (isHex(certData)) {
            certBytes = hexToBytes(certData);
        } else {
            certBytes = Base64.decode(certData, Base64.DEFAULT);
        }
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        Collection<? extends Certificate> certs = cf.generateCertificates(new ByteArrayInputStream(certBytes));
        List<X509Certificate> list = new ArrayList<>();
        for (Certificate cert : certs) {
            list.add((X509Certificate) cert);
        }
        return list;
    }

    /**
     * 解析 dataSignature 签名数据（hex 优先，回退 Base64）
     * 注意：SDK 现在只返回签名数据本身，不再包含 00 80 TLV 长度头，直接解码即可。
     */
    private byte[] decodeSignatureData(String signatureData) throws Exception {
        if (signatureData == null || signatureData.isEmpty()) {
            throw new Exception("dataSignature 为空，请先点击获取设备证书和签名按钮");
        }
        String s = signatureData.trim();
        if (isHex(s)) {
            return hexToBytes(s);
        }
        return Base64.decode(s, Base64.DEFAULT);
    }

    private static boolean isHex(String s) {
        if (s.isEmpty() || s.length() % 2 != 0) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) {
                return false;
            }
        }
        return true;
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4) + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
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
            Log.d("CATestActivity", "onRequestQposConnected");
            runOnUiThread(() -> tvCaCallbackResult.setText("CA测试状态: 设备连接成功"));
        }

        @Override
        public void onRequestQposDisconnected() {
            super.onRequestQposDisconnected();
            Log.d("CATestActivity", "onRequestQposDisconnected");
        }

        @Override
        public void onError(QPOSService.Error errorState) {
            super.onError(errorState);
            Log.d("CATestActivity", "onError" + errorState.toString());

            runOnUiThread(() -> {
                tvCaCallbackResult.setText("CA测试状态: " + errorState.toString());
            });
        }

        @Override
        public void onReturnDeviceCertAndSignatureResult(String certificates, String dataSignature) {
            super.onReturnDeviceCertAndSignatureResult(certificates, dataSignature);
            // 保存回调数据，供验签按钮使用
            deviceCertificates = certificates;
            deviceDataSignature = dataSignature;
            Log.d("CATestActivity", "onReturnDeviceCertAndSignatureResult certificates:" + certificates + " dataSignature:" + dataSignature);
            String msg = "获取设备证书和签名结果:\ncertificates: " + certificates + "\ndataSignature: " + dataSignature;
            runOnUiThread(() -> {
                tvCaCallbackResult.setText(msg);
                Toast.makeText(CATestActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }

        @Override
        public void onSaveDeviceCertResult(boolean f) {
            super.onSaveDeviceCertResult(f);
            Log.d("CATestActivity", "onSaveDeviceCertResult: " + f);
            String msg = "保存设备证书结果: " + f;
            runOnUiThread(() -> {
                tvCaCallbackResult.setText(msg);
                Toast.makeText(CATestActivity.this, msg, Toast.LENGTH_LONG).show();
            });
        }
    }
}
