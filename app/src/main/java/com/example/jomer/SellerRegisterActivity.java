package com.example.jomer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.view.View;
import android.view.ViewParent;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class SellerRegisterActivity extends AppCompatActivity {
    private static final String PREFS = "seller_prefs";

    private static final String KEY_PROFILE_USERNAME = "profile_username";
    private static final String KEY_PROFILE_GOV_ID = "profile_gov_id";
    private static final String KEY_PROFILE_EMAIL = "profile_email";
    private static final String KEY_PROFILE_PASSWORD = "profile_password";

    private static final String KEY_REG_FIRST = "reg_first_name";
    private static final String KEY_REG_MI = "reg_middle_initial";
    private static final String KEY_REG_LAST = "reg_last_name";
    private static final String KEY_REG_AGE = "reg_age";
    private static final String KEY_REG_GENDER = "reg_gender";
    private static final String KEY_REG_CONTACT = "reg_contact";
    private static final String KEY_REG_GOV_ID = "reg_gov_id";
    private static final String KEY_REGISTERED = "seller_registered";

    private TextInputEditText inputFirstName;
    private TextInputEditText inputMiddleInitial;
    private TextInputEditText inputLastName;
    private TextInputEditText inputAge;
    private MaterialAutoCompleteTextView inputGender;
    private TextInputEditText inputContactNumber;
    private TextInputEditText inputGovernmentId;
    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;
    private TextInputEditText inputConfirmPassword;
    private View btnRegister;
    private View scrollRegister;
    private boolean otpRequestInFlight;

    private Uri selectedGovIdUri;
    private String selectedGovIdDisplayName;

    private ActivityResultLauncher<String[]> pickGovIdLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_register);

        inputFirstName = findViewById(R.id.inputFirstName);
        inputMiddleInitial = findViewById(R.id.inputMiddleInitial);
        inputLastName = findViewById(R.id.inputLastName);
        inputAge = findViewById(R.id.inputAge);
        inputGender = findViewById(R.id.inputGender);
        inputContactNumber = findViewById(R.id.inputContactNumber);
        inputGovernmentId = findViewById(R.id.inputGovernmentId);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        inputConfirmPassword = findViewById(R.id.inputConfirmPassword);
        btnRegister = findViewById(R.id.btnRegisterSeller);
        scrollRegister = findViewById(R.id.scrollRegister);

        setupGenderDropdown();
        setupGovIdPicker();

        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> attemptRegister());
        }
    }

    private void setupGenderDropdown() {
        if (inputGender == null) {
            return;
        }
        String[] options = getResources().getStringArray(R.array.seller_gender_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, options);
        inputGender.setAdapter(adapter);
        inputGender.setKeyListener(null);
        inputGender.setOnClickListener(v -> inputGender.showDropDown());
        inputGender.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                inputGender.showDropDown();
            }
        });
    }

    private void setupGovIdPicker() {
        pickGovIdLauncher = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri == null) {
                return;
            }
            selectedGovIdUri = uri;
            selectedGovIdDisplayName = getDisplayName(uri);
            if (inputGovernmentId != null) {
                inputGovernmentId.setText(selectedGovIdDisplayName == null ? uri.toString() : selectedGovIdDisplayName);
            }
        });

        View btnPick = findViewById(R.id.btnPickGovernmentId);
        if (btnPick != null) {
            btnPick.setOnClickListener(v -> pickGovIdLauncher.launch(new String[] {
                "image/*",
                "application/pdf"
            }));
        }
        if (inputGovernmentId != null) {
            inputGovernmentId.setOnClickListener(v -> pickGovIdLauncher.launch(new String[] {
                "image/*",
                "application/pdf"
            }));
        }
    }

    private void attemptRegister() {
        clearFieldErrors();

        String first = readText(inputFirstName);
        String mi = readText(inputMiddleInitial);
        String last = readText(inputLastName);
        String ageText = readText(inputAge);
        String gender = inputGender == null || inputGender.getText() == null ? "" : inputGender.getText().toString().trim();
        String contact = readText(inputContactNumber);
        String govId = selectedGovIdUri == null ? "" : selectedGovIdUri.toString();
        String email = readText(inputEmail);
        String pass = readText(inputPassword);
        String confirm = readText(inputConfirmPassword);

        View firstInvalid = null;
        boolean invalid = false;

        if (first.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputFirstName : firstInvalid;
            setErrorRequired(inputFirstName);
        }
        if (last.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputLastName : firstInvalid;
            setErrorRequired(inputLastName);
        }
        if (ageText.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputAge : firstInvalid;
            setErrorRequired(inputAge);
        }
        if (gender.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputGender : firstInvalid;
            setErrorRequired(inputGender);
        }
        if (contact.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputContactNumber : firstInvalid;
            setErrorRequired(inputContactNumber);
        }
        if (govId.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputGovernmentId : firstInvalid;
            setErrorRequired(inputGovernmentId);
        }
        if (email.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputEmail : firstInvalid;
            setErrorRequired(inputEmail);
        }
        if (pass.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputPassword : firstInvalid;
            setErrorRequired(inputPassword);
        }
        if (confirm.isEmpty()) {
            invalid = true;
            firstInvalid = firstInvalid == null ? inputConfirmPassword : firstInvalid;
            setErrorRequired(inputConfirmPassword);
        }

        if (invalid) {
            focusField(firstInvalid);
            Toast.makeText(this, R.string.register_fill_required, Toast.LENGTH_SHORT).show();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (Exception e) {
            setErrorMessage(inputAge, getString(R.string.register_invalid_age));
            focusField(inputAge);
            Toast.makeText(this, R.string.register_invalid_age, Toast.LENGTH_SHORT).show();
            return;
        }
        if (age < 1 || age > 120) {
            setErrorMessage(inputAge, getString(R.string.register_invalid_age));
            focusField(inputAge);
            Toast.makeText(this, R.string.register_invalid_age, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            setErrorMessage(inputEmail, getString(R.string.profile_invalid_email));
            focusField(inputEmail);
            Toast.makeText(this, R.string.profile_invalid_email, Toast.LENGTH_SHORT).show();
            return;
        }

        if (pass.length() < 6) {
            setErrorMessage(inputPassword, getString(R.string.profile_password_too_short));
            focusField(inputPassword);
            Toast.makeText(this, R.string.profile_password_too_short, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!pass.equals(confirm)) {
            setErrorMessage(inputConfirmPassword, getString(R.string.register_password_mismatch));
            focusField(inputConfirmPassword);
            Toast.makeText(this, R.string.register_password_mismatch, Toast.LENGTH_SHORT).show();
            return;
        }

        setRegisterEnabled(false);
        otpRequestInFlight = true;
        Toast.makeText(this, R.string.requesting_otp, Toast.LENGTH_SHORT).show();
        btnRegister.postDelayed(() -> {
            if (otpRequestInFlight) {
                otpRequestInFlight = false;
                setRegisterEnabled(true);
                String baseUrl = BackendAuthApi.getBaseUrl(this);
                if (baseUrl.contains("10.0.2.2") || baseUrl.contains("10.0.3.2")) {
                    showServerSetupDialog(this::attemptRegister);
                    return;
                }
                showDebugErrorOrToast("Send OTP", "Timed out while requesting OTP. Check server and Wi‑Fi.");
            }
        }, 15000);

        BackendAuthApi.requestOtp(this, email, "register", new BackendAuthApi.Callback() {
            @Override
            public void onSuccess(org.json.JSONObject json) {
                setRegisterEnabled(true);
                otpRequestInFlight = false;
                String returnedOtp = json.optString("otp", "");
                if (returnedOtp != null && !returnedOtp.trim().isEmpty()) {
                    Toast.makeText(SellerRegisterActivity.this, "OTP: " + returnedOtp.trim(), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(SellerRegisterActivity.this, R.string.register_otp_message_format, Toast.LENGTH_SHORT).show();
                }
                showOtpDialogAndRegister(first, mi, last, age, gender, contact, govId, email, pass);
            }

            @Override
            public void onError(String message) {
                setRegisterEnabled(true);
                otpRequestInFlight = false;
                if (message != null && message.toLowerCase().contains("cannot reach server")) {
                    BackendAuthApi.autoDetectAndSaveBaseUrl(SellerRegisterActivity.this, new BackendAuthApi.AutoDetectCallback() {
                        @Override
                        public void onDetected() {
                            attemptRegister();
                        }

                        @Override
                        public void onNotDetected() {
                            showServerSetupDialog(() -> attemptRegister());
                        }
                    });
                    return;
                }
                showDebugErrorOrToast("Send OTP", message);
            }
        });
    }

    private void showOtpDialogAndRegister(
        String first,
        String mi,
        String last,
        int age,
        String gender,
        String contact,
        String govId,
        String email,
        String pass
    ) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(getString(R.string.profile_otp_hint));
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        layout.setBoxCornerRadii(18f, 18f, 18f, 18f);

        TextInputEditText input = new TextInputEditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(input);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.register_otp_title)
            .setMessage(getString(R.string.register_otp_message_format))
            .setView(layout)
            .setPositiveButton(R.string.confirm, null)
            .setNegativeButton(R.string.cancel, null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String entered = input.getText() == null ? "" : input.getText().toString().trim();
            if (entered.isEmpty()) {
                Toast.makeText(this, R.string.login_fill_required, Toast.LENGTH_SHORT).show();
                return;
            }
            BackendAuthApi.register(this, first, mi, last, age, gender, contact, govId, email, pass, entered, new BackendAuthApi.Callback() {
                @Override
                public void onSuccess(org.json.JSONObject json) {
                    SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
                    String displayName = buildDisplayName(first, mi, last);

                    prefs.edit()
                        .putBoolean(KEY_REGISTERED, true)
                        .putString(KEY_REG_FIRST, first)
                        .putString(KEY_REG_MI, mi)
                        .putString(KEY_REG_LAST, last)
                        .putInt(KEY_REG_AGE, age)
                        .putString(KEY_REG_GENDER, gender)
                        .putString(KEY_REG_CONTACT, contact)
                        .putString(KEY_REG_GOV_ID, govId)
                        .putString(KEY_PROFILE_USERNAME, displayName)
                        .putString(KEY_PROFILE_GOV_ID, govId)
                        .putString(KEY_PROFILE_EMAIL, email)
                        .putString(KEY_PROFILE_PASSWORD, pass)
                        .apply();

                    dialog.dismiss();
                    Toast.makeText(SellerRegisterActivity.this, R.string.register_success, Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(SellerRegisterActivity.this, SellerHomeActivity.class));
                    finish();
                }

                @Override
                public void onError(String message) {
                    if (message != null && message.toLowerCase().contains("cannot reach server")) {
                        dialog.dismiss();
                        BackendAuthApi.autoDetectAndSaveBaseUrl(SellerRegisterActivity.this, new BackendAuthApi.AutoDetectCallback() {
                            @Override
                            public void onDetected() {
                                attemptRegister();
                            }

                            @Override
                            public void onNotDetected() {
                                showServerSetupDialog(() -> attemptRegister());
                            }
                        });
                        return;
                    }
                    showDebugErrorOrToast("Register", message);
                }
            });
        }));

        dialog.show();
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

    private void setRegisterEnabled(boolean enabled) {
        if (btnRegister != null) {
            btnRegister.setEnabled(enabled);
        }
    }

    private void clearFieldErrors() {
        clearError(inputFirstName);
        clearError(inputMiddleInitial);
        clearError(inputLastName);
        clearError(inputAge);
        clearError(inputGender);
        clearError(inputContactNumber);
        clearError(inputGovernmentId);
        clearError(inputEmail);
        clearError(inputPassword);
        clearError(inputConfirmPassword);
    }

    private void clearError(@Nullable View view) {
        TextInputLayout layout = findTextInputLayout(view);
        if (layout != null) {
            layout.setError(null);
        }
    }

    private void setErrorRequired(@Nullable View view) {
        setErrorMessage(view, getString(R.string.field_required));
    }

    private void setErrorMessage(@Nullable View view, String message) {
        TextInputLayout layout = findTextInputLayout(view);
        if (layout != null) {
            layout.setError(message);
        }
    }

    @Nullable
    private TextInputLayout findTextInputLayout(@Nullable View view) {
        if (view == null) {
            return null;
        }
        ViewParent p = view.getParent();
        for (int i = 0; i < 4 && p != null; i++) {
            if (p instanceof TextInputLayout) {
                return (TextInputLayout) p;
            }
            p = p.getParent();
        }
        return null;
    }

    private void focusField(@Nullable View view) {
        if (view == null) {
            return;
        }
        view.requestFocus();
        if (scrollRegister instanceof androidx.core.widget.NestedScrollView) {
            androidx.core.widget.NestedScrollView sv = (androidx.core.widget.NestedScrollView) scrollRegister;
            sv.post(() -> sv.smoothScrollTo(0, view.getTop()));
        }
    }

    @Nullable
    private String getDisplayName(Uri uri) {
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    return cursor.getString(idx);
                }
            }
        } catch (Exception ignored) {
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    private static String buildDisplayName(String first, String mi, String last) {
        String m = mi == null ? "" : mi.trim();
        if (!m.isEmpty()) {
            return String.format(Locale.US, "%s %s. %s", first, m.substring(0, 1).toUpperCase(Locale.US), last).trim();
        }
        return String.format(Locale.US, "%s %s", first, last).trim();
    }

    private static String readText(@Nullable TextInputEditText input) {
        if (input == null || input.getText() == null) {
            return "";
        }
        return input.getText().toString().trim();
    }
}
