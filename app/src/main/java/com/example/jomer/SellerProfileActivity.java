package com.example.jomer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;
import java.util.Random;

public class SellerProfileActivity extends AppCompatActivity {
    private static final String PREFS = "seller_prefs";
    private static final String KEY_USERNAME = "profile_username";
    private static final String KEY_GOV_ID = "profile_gov_id";
    private static final String KEY_GOV_ID_URI = "profile_gov_id_uri";
    private static final String KEY_EMAIL = "profile_email";
    private static final String KEY_PASSWORD = "profile_password";

    private TextInputEditText inputUsername;
    private TextInputEditText inputGovernmentId;
    private ImageView imgGovernmentId;
    private TextInputEditText inputEmail;
    private TextInputEditText inputCurrentPassword;
    private TextInputEditText inputNewPassword;
    private SellerBarChartView chartLoginFrequency;

    private Uri pendingGovIdUri;

    private final ActivityResultLauncher<String> pickGovIdLauncher =
        registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri == null) {
                return;
            }
            pendingGovIdUri = uri;
            if (imgGovernmentId != null) {
                imgGovernmentId.setImageURI(uri);
                imgGovernmentId.setVisibility(View.VISIBLE);
            }
        });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_profile);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        inputUsername = findViewById(R.id.inputUsername);
        inputGovernmentId = findViewById(R.id.inputGovernmentId);
        imgGovernmentId = findViewById(R.id.imgGovernmentId);
        inputEmail = findViewById(R.id.inputEmail);
        inputCurrentPassword = findViewById(R.id.inputCurrentPassword);
        inputNewPassword = findViewById(R.id.inputNewPassword);
        chartLoginFrequency = findViewById(R.id.chartLoginFrequency);

        String savedUsername = prefs.getString(KEY_USERNAME, "Seller");
        String savedGovId = prefs.getString(KEY_GOV_ID, "");
        String savedGovIdUri = prefs.getString(KEY_GOV_ID_URI, "");
        String savedEmail = prefs.getString(KEY_EMAIL, "seller@email.com");

        if (inputUsername != null) {
            inputUsername.setText(savedUsername);
        }
        if (inputGovernmentId != null) {
            inputGovernmentId.setText(savedGovId);
        }
        if (inputEmail != null) {
            inputEmail.setText(savedEmail);
        }
        if (imgGovernmentId != null && savedGovIdUri != null && !savedGovIdUri.trim().isEmpty()) {
            imgGovernmentId.setImageURI(Uri.parse(savedGovIdUri));
            imgGovernmentId.setVisibility(View.VISIBLE);
        }

        View btnSaveUsername = findViewById(R.id.btnSaveUsername);
        btnSaveUsername.setOnClickListener(v -> {
            String name = readText(inputUsername);
            if (name.isEmpty()) {
                name = "Seller";
            }
            prefs.edit().putString(KEY_USERNAME, name).apply();
            Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
        });

        View btnChooseGovId = findViewById(R.id.btnChooseGovId);
        btnChooseGovId.setOnClickListener(v -> pickGovIdLauncher.launch("image/*"));

        View btnSaveGovId = findViewById(R.id.btnSaveGovId);
        btnSaveGovId.setOnClickListener(v -> {
            String govId = readText(inputGovernmentId);
            SharedPreferences.Editor e = prefs.edit().putString(KEY_GOV_ID, govId);
            if (pendingGovIdUri != null) {
                e.putString(KEY_GOV_ID_URI, pendingGovIdUri.toString());
            }
            e.apply();
            Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
        });

        View btnChangeEmail = findViewById(R.id.btnChangeEmail);
        btnChangeEmail.setOnClickListener(v -> {
            String email = readText(inputEmail);
            if (!email.contains("@") || !email.contains(".")) {
                Toast.makeText(this, R.string.profile_invalid_email, Toast.LENGTH_SHORT).show();
                return;
            }
            requestOtpAndRun(() -> {
                prefs.edit().putString(KEY_EMAIL, email).apply();
                Toast.makeText(this, R.string.profile_email_updated, Toast.LENGTH_SHORT).show();
            });
        });

        View btnChangePassword = findViewById(R.id.btnChangePassword);
        btnChangePassword.setOnClickListener(v -> {
            String current = readText(inputCurrentPassword);
            String newPass = readText(inputNewPassword);
            String savedPass = prefs.getString(KEY_PASSWORD, "123456");

            if (!savedPass.equals(current)) {
                Toast.makeText(this, R.string.profile_wrong_password, Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPass.length() < 6) {
                Toast.makeText(this, R.string.profile_password_too_short, Toast.LENGTH_SHORT).show();
                return;
            }
            requestOtpAndRun(() -> {
                prefs.edit().putString(KEY_PASSWORD, newPass).apply();
                if (inputCurrentPassword != null) {
                    inputCurrentPassword.setText("");
                }
                if (inputNewPassword != null) {
                    inputNewPassword.setText("");
                }
                Toast.makeText(this, R.string.profile_password_updated, Toast.LENGTH_SHORT).show();
            });
        });

        if (chartLoginFrequency != null) {
            chartLoginFrequency.setData(
                new float[] { 1f, 2f, 3f, 2f, 4f, 2f, 3f },
                new int[] {
                    getColor(R.color.category_pink),
                    getColor(R.color.category_cream),
                    getColor(R.color.category_mint),
                    getColor(R.color.category_peach),
                    getColor(R.color.category_brown)
                }
            );
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavSeller);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.seller_nav_home) {
                startActivity(new Intent(this, SellerHomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
                return true;
            }
            if (id == R.id.seller_nav_my_cakes) {
                startActivity(new Intent(this, SellerMyCakesActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
                return true;
            }
            if (id == R.id.seller_nav_my_orders) {
                startActivity(new Intent(this, SellerOrdersActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
                return true;
            }
            if (id == R.id.seller_nav_my_shop) {
                startActivity(new Intent(this, SellerMyShopActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
                return true;
            }
            if (id == R.id.seller_nav_profit) {
                startActivity(new Intent(this, SellerProfitActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
                return true;
            }
            if (id == R.id.seller_nav_profile) {
                return true;
            }
            return false;
        });
        bottomNav.setSelectedItemId(R.id.seller_nav_profile);
    }

    private void requestOtpAndRun(Runnable onSuccess) {
        int otp = 100000 + new Random().nextInt(900000);
        String otpText = String.format(Locale.US, "%06d", otp);

        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(getString(R.string.profile_otp_hint));
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        layout.setBoxCornerRadii(18f, 18f, 18f, 18f);

        TextInputEditText input = new TextInputEditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(input);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.profile_otp_title)
            .setMessage(getString(R.string.profile_otp_message_format, otpText))
            .setView(layout)
            .setPositiveButton(R.string.confirm, null)
            .setNegativeButton(R.string.cancel, null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String entered = input.getText() == null ? "" : input.getText().toString().trim();
            if (!otpText.equals(entered)) {
                Toast.makeText(this, R.string.profile_wrong_otp, Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            onSuccess.run();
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

