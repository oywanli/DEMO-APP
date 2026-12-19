package com.example.demoapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.dspread.xpos.CQPOSService;
import com.dspread.xpos.QPOSService;

import java.util.Hashtable;

public class PosInfoActivity extends AppCompatActivity {
    private static final long QUERY_TIMEOUT_MS = 15_000;
    private static final String[] POS_ID_FIELDS = {"posId", "csn", "psamId", "nfcID"};
    private static final String[] POS_INFO_FIELDS = {
            "bootloaderVersion", "firmwareVersion", "hardwareVersion", "SUB",
            "isUsbConnected", "isCharging", "batteryLevel", "batteryPercentage",
            "isSupportedTrack1", "isSupportedTrack2", "isSupportedTrack3",
            "PCI_firmwareVersion", "PCI_hardwareVersion", "compileTime"
    };
    private static final String[] KEY_CHECK_FIELDS = {
            "MKSK_TMK_KCV", "DUKPT_PIN_IPEK_KCV", "DUKPT_PIN_KSN",
            "DUKPT_EMV_IPEK_KCV", "DUKPT_EMV_KSN", "DUKPT_TRK_IPEK_KCV", "DUKPT_TRK_KSN",
            "MKSK_PIK_KCV", "MKSK_TDK_KCV", "MKSK_TTK_KCV", "MKSK_MCK_KCV", "TCK_KCV", "MAGK_KCV"
    };

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable queryTimeout = () -> finishQuery(R.string.pos_info_timeout);
    private QPOSService pos;
    private PosListener listener;
    private TextView resultView;
    private View[] queryButtons;
    @StringRes private int pendingQuery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pos_info);
        resultView = findViewById(R.id.tv_pos_info_result);
        queryButtons = new View[]{
                findViewById(R.id.btn_get_pos_id), findViewById(R.id.btn_get_pos_info),
                findViewById(R.id.btn_get_key_check_value), findViewById(R.id.btn_get_update_check_value)
        };
        queryButtons[0].setOnClickListener(v -> query(R.string.pos_info_get_id));
        queryButtons[1].setOnClickListener(v -> query(R.string.pos_info_get_device));
        queryButtons[2].setOnClickListener(v -> query(R.string.pos_info_get_key_kcv));
        queryButtons[3].setOnClickListener(v -> query(R.string.pos_info_get_update_check));
    }

    @Override
    protected void onStart() {
        super.onStart();
        try {
            pos = QPOSService.getInstance(getApplicationContext(), QPOSService.CommunicationMode.UART_SERVICE);
            if (pos != null) {
                pos.setContext(getApplicationContext());
                listener = new PosListener();
                pos.initListener(listener);
                pos.openUart();
                setButtonsEnabled(true);
                return;
            }
        } catch (RuntimeException e) {
            closePos();
        }
        setButtonsEnabled(false);
        resultView.setText(R.string.pos_info_unavailable);
    }

    @Override
    protected void onStop() {
        if (pendingQuery != 0) {
            resultView.setText(R.string.pos_info_ready);
        }
        mainHandler.removeCallbacksAndMessages(null);
        pendingQuery = 0;
        closePos();
        super.onStop();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.hold, R.anim.slide_down);
    }

    private void closePos() {
        QPOSService service = pos;
        PosListener previousListener = listener;
        listener = null;
        pos = null;
        if (service != null && previousListener != null) {
            try {
                // The SDK service is shared. Drop this Activity's listener when leaving the page.
                service.initListener(new CQPOSService());
            } catch (RuntimeException ignored) {
                // A disconnected SDK may no longer accept a listener.
            }
            try {
                service.closeUart();
            } catch (RuntimeException ignored) {
                // The connection may already be closed.
            }
        }
    }

    private void query(@StringRes int kind) {
        if (pos == null || pendingQuery != 0) {
            return;
        }
        pendingQuery = kind;
        setButtonsEnabled(false);
        resultView.setText(getString(R.string.pos_info_waiting, getString(kind)));
        mainHandler.postDelayed(queryTimeout, QUERY_TIMEOUT_MS);
        try {
            if (kind == R.string.pos_info_get_id) {
                pos.getQposId();
            } else if (kind == R.string.pos_info_get_device) {
                pos.getQposInfo();
            } else if (kind == R.string.pos_info_get_key_kcv) {
                pos.getKeyCheckValue(0, QPOSService.CHECKVALUE_KEYTYPE.DUKPT_MKSK_ALLTYPE);
            } else if (kind == R.string.pos_info_get_update_check) {
                String value = pos.getUpdateCheckValue();
                if (pendingQuery == kind && value != null && !value.trim().isEmpty()) {
                    showResult(kind, value);
                }
            }
        } catch (RuntimeException e) {
            if (pendingQuery == kind) {
                finishQuery(R.string.pos_info_request_failed);
            }
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        for (View button : queryButtons) {
            button.setEnabled(enabled);
        }
    }

    private void finishQuery(@StringRes int message) {
        finishQuery(getString(message));
    }

    private void finishQuery(String message) {
        mainHandler.removeCallbacks(queryTimeout);
        pendingQuery = 0;
        setButtonsEnabled(pos != null);
        resultView.setText(message);
    }

    private void showResult(@StringRes int kind, String result) {
        String body = result == null || result.trim().isEmpty() ? getString(R.string.pos_info_empty) : result;
        finishQuery(getString(R.string.pos_info_result, getString(kind), body));
    }

    private String formatFields(Hashtable<String, String> data, String[] keys) {
        StringBuilder content = new StringBuilder();
        for (String key : keys) {
            String value = data == null ? null : data.get(key);
            if (value != null && !value.trim().isEmpty()) {
                if (content.length() > 0) {
                    content.append('\n');
                }
                content.append(getString(R.string.pos_info_field, key, value));
            }
        }
        return content.toString();
    }

    private final class PosListener extends CQPOSService {
        private void postResult(@StringRes int kind, String result) {
            mainHandler.post(() -> {
                if (listener == this && pendingQuery == kind) {
                    showResult(kind, result);
                }
            });
        }

        private void postStatus(String message) {
            mainHandler.post(() -> {
                if (listener == this) {
                    finishQuery(message);
                }
            });
        }

        @Override
        public void onQposIdResult(Hashtable<String, String> data) {
            postResult(R.string.pos_info_get_id, formatFields(data, POS_ID_FIELDS));
        }

        @Override
        public void onQposInfoResult(Hashtable<String, String> data) {
            postResult(R.string.pos_info_get_device, formatFields(data, POS_INFO_FIELDS));
        }

        @Override
        public void onGetKeyCheckValue(Hashtable<String, String> data) {
            // Render only the documented KCV/KSN fields, not arbitrary SDK fields or keys.
            postResult(R.string.pos_info_get_key_kcv, formatFields(data, KEY_CHECK_FIELDS));
        }

        @Override
        public void onRequestUpdateKey(String value) {
            postResult(R.string.pos_info_get_update_check, value);
        }

        @Override
        public void onRequestQposDisconnected() {
            postStatus(getString(R.string.pos_info_disconnected));
        }

        @Override
        public void onRequestNoQposDetected() {
            postStatus(getString(R.string.pos_info_disconnected));
        }

        @Override
        public void onError(QPOSService.Error error) {
            postStatus(getString(R.string.pos_info_sdk_error, error));
        }
    }
}
