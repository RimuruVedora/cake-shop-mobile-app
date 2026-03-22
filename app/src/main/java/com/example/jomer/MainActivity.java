package com.example.jomer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                return true;
            }
            showAuthRequiredModal();
            return false;
        });
        bottomNav.setOnItemReselectedListener(item -> {
            if (item.getItemId() != R.id.nav_home) {
                showAuthRequiredModal();
            }
        });
        bottomNav.setSelectedItemId(R.id.nav_home);

        findViewById(R.id.btnProfile).setOnClickListener(v -> showAuthRequiredModal());
        findViewById(R.id.btnCart).setOnClickListener(v -> showAuthRequiredModal());
        findViewById(R.id.btnCakeLogo).setOnClickListener(v -> showAuthRequiredModal());
        findViewById(R.id.cardHero).setOnClickListener(v -> showAuthRequiredModal());
        findViewById(R.id.cardTreatRedVelvet).setOnClickListener(v -> showAuthRequiredModal());
        findViewById(R.id.cardTreatChocolate).setOnClickListener(v -> showAuthRequiredModal());
        findViewById(R.id.cardTreatStrawberry).setOnClickListener(v -> showAuthRequiredModal());
    }

    private void showAuthRequiredModal() {
        View view = getLayoutInflater().inflate(R.layout.dialog_auth_required, null);
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
            .setView(view)
            .create();

        view.findViewById(R.id.btnCustomerLogin).setOnClickListener(v -> {
            Toast.makeText(this, "Customer Login", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        view.findViewById(R.id.btnCustomerRegister).setOnClickListener(v -> {
            Toast.makeText(this, "Customer Register", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        view.findViewById(R.id.btnSellerLogin).setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, SellerLoginActivity.class));
        });
        view.findViewById(R.id.btnSellerRegister).setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, SellerRegisterActivity.class));
        });
        view.findViewById(R.id.btnClose).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
