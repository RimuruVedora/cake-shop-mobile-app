package com.example.jomer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class SellerProfitActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_profit);

        TextView txtTotalSales = findViewById(R.id.txtTotalSales);
        TextView txtTotalOrders = findViewById(R.id.txtTotalOrders);
        TextView txtDeliveredOrders = findViewById(R.id.txtDeliveredOrders);
        TextView txtFailedOrders = findViewById(R.id.txtFailedOrders);
        TextView txtNetProfit = findViewById(R.id.txtNetProfit);
        SellerPieChartView chartOrdersPie = findViewById(R.id.chartOrdersPie);
        SellerBarChartView chartSalesBar = findViewById(R.id.chartSalesBar);

        ProfitSummary summary = seedSampleProfit();
        txtTotalSales.setText(formatCurrency(summary.totalSales));
        txtTotalOrders.setText(String.valueOf(summary.totalOrders));
        txtDeliveredOrders.setText(String.valueOf(summary.deliveredOrders));
        txtFailedOrders.setText(String.valueOf(summary.failedOrders));
        txtNetProfit.setText(formatCurrency(summary.netProfit));

        int pendingOrders = Math.max(0, summary.totalOrders - summary.deliveredOrders - summary.failedOrders);
        if (chartOrdersPie != null) {
            chartOrdersPie.setData(
                new float[] { summary.deliveredOrders, pendingOrders, summary.failedOrders },
                new int[] {
                    getColor(R.color.cake_accent_green),
                    getColor(R.color.category_peach),
                    getColor(R.color.cake_primary)
                }
            );
        }
        if (chartSalesBar != null) {
            chartSalesBar.setData(
                new float[] { 420f, 380f, 340f },
                new int[] {
                    getColor(R.color.category_pink),
                    getColor(R.color.category_mint),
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
                return true;
            }
            if (id == R.id.seller_nav_profile) {
                startActivity(new Intent(this, SellerProfileActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
                return true;
            }
            return false;
        });
        bottomNav.setSelectedItemId(R.id.seller_nav_profit);
    }

    private ProfitSummary seedSampleProfit() {
        ProfitSummary s = new ProfitSummary();
        s.totalOrders = 18;
        s.deliveredOrders = 14;
        s.failedOrders = 1;
        s.totalSales = 1140.00;
        s.netProfit = 760.00;
        return s;
    }

    private static String formatCurrency(double value) {
        return String.format(Locale.US, "₱%.2f", value);
    }

    private static final class ProfitSummary {
        int totalOrders;
        int deliveredOrders;
        int failedOrders;
        double totalSales;
        double netProfit;
    }
}
