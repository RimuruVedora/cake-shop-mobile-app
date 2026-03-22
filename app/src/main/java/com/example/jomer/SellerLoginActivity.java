package com.example.jomer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SellerLoginActivity extends AppCompatActivity {
    private static final String PREFS = "seller_prefs";
    private static final String KEY_PROFILE_EMAIL = "profile_email";
    private static final String KEY_PROFILE_PASSWORD = "profile_password";
    private static final String KEY_SELLER_LOGGED_IN = "seller_logged_in";

    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;
    private TextInputEditText inputOtp;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_login);

        inputEmail = findViewById(R.id.inputSellerEmail);
        inputPassword = findViewById(R.id.inputSellerPassword);
        inputOtp = findViewById(R.id.inputSellerOtp);

        View btnSendOtp = findViewById(R.id.btnSendOtp);
        btnSendOtp.setOnClickListener(v -> sendOtp());

        View btnLogin = findViewById(R.id.btnSellerLogin);
        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void sendOtp() {
        String email = readText(inputEmail);
        if (!email.contains("@") || !email.contains(".")) {
            Toast.makeText(this, R.string.profile_invalid_email, Toast.LENGTH_SHORT).show();
            return;
        }
        BackendAuthApi.requestOtp(this, email, "login", new BackendAuthApi.Callback() {
            @Override
            public void onSuccess(org.json.JSONObject json) {
                String returnedOtp = json.optString("otp", "");
                if (returnedOtp != null && !returnedOtp.trim().isEmpty()) {
                    Toast.makeText(SellerLoginActivity.this, "OTP: " + returnedOtp.trim(), Toast.LENGTH_LONG).show();
                    return;
                }
                Toast.makeText(SellerLoginActivity.this, R.string.login_otp_message_format, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                if (message != null && message.toLowerCase().contains("cannot reach server")) {
                    BackendAuthApi.autoDetectAndSaveBaseUrl(SellerLoginActivity.this, new BackendAuthApi.AutoDetectCallback() {
                        @Override
                        public void onDetected() {
                            sendOtp();
                        }

                        @Override
                        public void onNotDetected() {
                            showServerSetupDialog(() -> sendOtp());
                        }
                    });
                    return;
                }
                showDebugErrorOrToast("Send OTP", message);
            }
        });
    }

    private void attemptLogin() {
        String email = readText(inputEmail);
        String pass = readText(inputPassword);
        String otp = readText(inputOtp);

        if (email.isEmpty() || pass.isEmpty() || otp.isEmpty()) {
            Toast.makeText(this, R.string.login_fill_required, Toast.LENGTH_SHORT).show();
            return;
        }
        BackendAuthApi.login(this, email, pass, otp, new BackendAuthApi.Callback() {
            @Override
            public void onSuccess(org.json.JSONObject json) {
                SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
                prefs.edit()
                    .putBoolean(KEY_SELLER_LOGGED_IN, true)
                    .putString(KEY_PROFILE_EMAIL, email)
                    .putString(KEY_PROFILE_PASSWORD, pass)
                    .apply();

                Toast.makeText(SellerLoginActivity.this, R.string.login_success, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SellerLoginActivity.this, SellerHomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
            }

            @Override
            public void onError(String message) {
                if (message != null && message.toLowerCase().contains("cannot reach server")) {
                    BackendAuthApi.autoDetectAndSaveBaseUrl(SellerLoginActivity.this, new BackendAuthApi.AutoDetectCallback() {
                        @Override
                        public void onDetected() {
                            attemptLogin();
                        }

                        @Override
                        public void onNotDetected() {
                            showServerSetupDialog(() -> attemptLogin());
                        }
                    });
                    return;
                }
                showDebugErrorOrToast("Login", message);
            }
        });
    }

    private void showDebugErrorOrToast(String action, String message) {
        String baseUrl = BackendAuthApi.getBaseUrl(this);
        String m = message == null ? "Request failed." : message.trim();
        String details = "Action: " + action + "\nServer: " + baseUrl + "\nError: " + m;

        if (!BuildConfig.DEBUG) {
            Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.debug_error_title)
            .setMessage(details)
            .setPositiveButton(R.string.copy, (d, which) -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("jomer_debug", details));
                    Toast.makeText(this, R.string.debug_copied, Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton(R.string.close, null)
            .show();
    }

    private void showServerSetupDialog(Runnable retry) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(getString(R.string.backend_url_hint));
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        layout.setBoxCornerRadii(18f, 18f, 18f, 18f);

        TextInputEditText input = new TextInputEditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(BackendAuthApi.getBaseUrlForUserInput(this));
        layout.addView(input);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.backend_url_title)
            .setMessage(R.string.backend_url_message)
            .setView(layout)
            .setPositiveButton(R.string.confirm, null)
            .setNegativeButton(R.string.cancel, null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String entered = input.getText() == null ? "" : input.getText().toString().trim();
            if (entered.isEmpty()) {
                return;
            }
            BackendAuthApi.setBaseUrl(this, entered);
            dialog.dismiss();
            retry.run();
        }));

        dialog.show();
    }

    private static String readText(@Nullable TextInputEditText input) {
        if (input == null || input.getText() == null) {
            return "";
        }
        return input.getText().toString().trim();
    }
}
