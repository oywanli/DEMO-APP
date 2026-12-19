package com.example.demoapp.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * 3DES 工具类
 * 逻辑取自 pos_android_studio_demo 工程 DeviceUpdataFragment 更新工作密钥
 * 时使用的 DES.TriDesEncryption（DESede/ECB/NoPadding）。
 */
public class DES {

    // 3DES encryption
    public static byte[] TriDesEncryption(byte[] byteKey, byte[] dec) {
        try {
            byte[] en_key = new byte[24];
            if (byteKey.length == 16) {
                System.arraycopy(byteKey, 0, en_key, 0, 16);
                System.arraycopy(byteKey, 0, en_key, 16, 8);
            } else if (byteKey.length == 8) {
                System.arraycopy(byteKey, 0, en_key, 0, 8);
                System.arraycopy(byteKey, 0, en_key, 8, 8);
                System.arraycopy(byteKey, 0, en_key, 16, 8);
            } else {
                en_key = byteKey;
            }
            SecretKeySpec key = new SecretKeySpec(en_key, "DESede");

            Cipher ecipher = Cipher.getInstance("DESede/ECB/NoPadding");
            ecipher.init(Cipher.ENCRYPT_MODE, key);

            // Encrypt
            return ecipher.doFinal(dec);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
