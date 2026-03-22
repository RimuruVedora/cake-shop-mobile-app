package com.example.jomer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Locale;

public class SellerMyShopActivity extends AppCompatActivity {
    private static final String PREFS = "seller_prefs";
    private static final String KEY_SHOP_NAME = "shop_name";

    private TextInputEditText inputShopName;
    private LinearLayout listShopProducts;

    private final ArrayList<Product> products = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_my_shop);

        inputShopName = findViewById(R.id.inputShopName);
        listShopProducts = findViewById(R.id.listShopProducts);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String savedName = prefs.getString(KEY_SHOP_NAME, "My Cake Shop");
        if (inputShopName != null) {
            inputShopName.setText(savedName);
        }

        View btnSave = findViewById(R.id.btnSaveShopName);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String name = inputShopName == null || inputShopName.getText() == null
                    ? ""
                    : inputShopName.getText().toString().trim();
                if (name.isEmpty()) {
                    name = "My Cake Shop";
                }
                prefs.edit().putString(KEY_SHOP_NAME, name).apply();
                Toast.makeText(this, R.string.shop_name_saved, Toast.LENGTH_SHORT).show();
            });
        }

        seedSampleProducts();
        renderProducts();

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
                return true;
            }
            if (id == R.id.seller_nav_profit) {
                startActivity(new Intent(this, SellerProfitActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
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
        bottomNav.setSelectedItemId(R.id.seller_nav_my_shop);
    }

    private void seedSampleProducts() {
        products.clear();

        Product p1 = new Product(
            getString(R.string.treat_red_velvet),
            getString(R.string.category_birthday_plain)
        );
        p1.reviews.add(new Review("Ava Cruz", 5, "Super moist and not too sweet."));
        p1.reviews.add(new Review("Noah Reyes", 4, "Great frosting. Will order again."));
        products.add(p1);

        Product p2 = new Product(
            getString(R.string.treat_chocolate),
            getString(R.string.category_pastries_plain)
        );
        p2.reviews.add(new Review("Mia Flores", 5, "Chocolate lovers dream."));
        products.add(p2);

        Product p3 = new Product(
            getString(R.string.treat_strawberry),
            getString(R.string.category_wedding_plain)
        );
        products.add(p3);
    }

    private void renderProducts() {
        if (listShopProducts == null) {
            return;
        }
        listShopProducts.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Product product : products) {
            View row = inflater.inflate(R.layout.item_seller_shop_product, listShopProducts, false);

            TextView name = row.findViewById(R.id.txtProductName);
            TextView category = row.findViewById(R.id.txtCategory);
            TextView avg = row.findViewById(R.id.txtAverageRating);
            TextView count = row.findViewById(R.id.txtReviewCount);
            View btn = row.findViewById(R.id.btnViewReviews);

            name.setText(product.name);
            category.setText(product.category);
            avg.setText(getString(R.string.average_rating_format, product.getAverageRating()));
            count.setText(getString(R.string.review_count_format, product.reviews.size()));

            btn.setOnClickListener(v -> showReviews(product));

            listShopProducts.addView(row);
        }

        if (listShopProducts.getChildCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_reviews_found);
            empty.setTextColor(getColor(R.color.cake_primary_muted));
            empty.setTextSize(13f);
            empty.setPadding(6, 18, 6, 18);
            listShopProducts.addView(empty);
        }
    }

    private void showReviews(Product product) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(14);
        content.setPadding(p, p, p, p);

        if (product.reviews.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_reviews_found);
            empty.setTextColor(getColor(R.color.cake_primary_muted));
            empty.setTextSize(13f);
            content.addView(empty);
        } else {
            for (int i = 0; i < product.reviews.size(); i++) {
                Review r = product.reviews.get(i);

                TextView title = new TextView(this);
                title.setText(String.format(Locale.US, "%s • %d/5", r.customerName, r.rating));
                title.setTextColor(getColor(R.color.cake_primary));
                title.setTextSize(13f);
                title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
                content.addView(title);

                TextView message = new TextView(this);
                message.setText(r.message);
                message.setTextColor(getColor(R.color.cake_primary_muted));
                message.setTextSize(12f);
                message.setPadding(0, dp(4), 0, dp(12));
                content.addView(message);
            }
        }

        new MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.reviews_for_product_format, product.name))
            .setView(content)
            .setPositiveButton(R.string.close, null)
            .show();
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }

    private static final class Product {
        final String name;
        final String category;
        final ArrayList<Review> reviews = new ArrayList<>();

        Product(String name, String category) {
            this.name = name;
            this.category = category;
        }

        float getAverageRating() {
            if (reviews.isEmpty()) {
                return 0f;
            }
            int sum = 0;
            for (Review r : reviews) {
                sum += r.rating;
            }
            return (float) sum / (float) reviews.size();
        }
    }

    private static final class Review {
        final String customerName;
        final int rating;
        final String message;

        Review(String customerName, int rating, String message) {
            this.customerName = customerName;
            this.rating = rating;
            this.message = message;
        }
    }
}
