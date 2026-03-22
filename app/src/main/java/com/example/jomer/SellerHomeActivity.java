package com.example.jomer;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class SellerHomeActivity extends AppCompatActivity {
    public static final String EXTRA_SCROLL_TO = "extra_scroll_to";
    public static final String SCROLL_TO_ORDERS = "orders";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_home);

        findViewById(R.id.btnAcceptOrder1).setOnClickListener(v -> acceptOrder(v, 1));
        findViewById(R.id.btnRejectOrder1).setOnClickListener(v -> rejectOrder(v, 1));
        findViewById(R.id.btnAcceptOrder2).setOnClickListener(v -> acceptOrder(v, 2));
        findViewById(R.id.btnRejectOrder2).setOnClickListener(v -> rejectOrder(v, 2));

        View card1 = findViewById(R.id.cardCake1);
        TextView cakeName1 = findViewById(R.id.txtCakeName1);
        TextView cakePrice1 = findViewById(R.id.txtCakePrice1);
        TextView cakeDesc1 = findViewById(R.id.txtCakeDesc1);
        findViewById(R.id.btnEditCake1).setOnClickListener(v -> showEditCakeDialog(card1, cakeName1, cakePrice1, cakeDesc1));
        findViewById(R.id.btnDeleteCake1).setOnClickListener(v -> confirmDeleteCake(card1, cakeName1));

        View card2 = findViewById(R.id.cardCake2);
        TextView cakeName2 = findViewById(R.id.txtCakeName2);
        TextView cakePrice2 = findViewById(R.id.txtCakePrice2);
        TextView cakeDesc2 = findViewById(R.id.txtCakeDesc2);
        findViewById(R.id.btnEditCake2).setOnClickListener(v -> showEditCakeDialog(card2, cakeName2, cakePrice2, cakeDesc2));
        findViewById(R.id.btnDeleteCake2).setOnClickListener(v -> confirmDeleteCake(card2, cakeName2));

        View card3 = findViewById(R.id.cardCake3);
        TextView cakeName3 = findViewById(R.id.txtCakeName3);
        TextView cakePrice3 = findViewById(R.id.txtCakePrice3);
        TextView cakeDesc3 = findViewById(R.id.txtCakeDesc3);
        findViewById(R.id.btnEditCake3).setOnClickListener(v -> showEditCakeDialog(card3, cakeName3, cakePrice3, cakeDesc3));
        findViewById(R.id.btnDeleteCake3).setOnClickListener(v -> confirmDeleteCake(card3, cakeName3));

        TextInputEditText search = findViewById(R.id.inputSellerSearch);
        if (search != null) {
            search.addTextChangedListener(new SimpleTextWatcher(text -> {
                String q = text == null ? "" : text.toString();
                filterCakes(q, card1, cakeName1, card2, cakeName2, card3, cakeName3);
            }));
        }

        NestedScrollView scroll = findViewById(R.id.scrollSeller);
        View sectionCakes = findViewById(R.id.sectionMyCakes);
        View sectionOrders = findViewById(R.id.sectionOrders);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavSeller);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.seller_nav_home) {
                scroll.smoothScrollTo(0, 0);
                return true;
            }
            if (id == R.id.seller_nav_my_cakes) {
                startActivity(new Intent(this, SellerMyCakesActivity.class));
                return true;
            }
            if (id == R.id.seller_nav_my_orders) {
                startActivity(new Intent(this, SellerOrdersActivity.class));
                return true;
            }
            if (id == R.id.seller_nav_my_shop) {
                startActivity(new Intent(this, SellerMyShopActivity.class));
                return true;
            }
            if (id == R.id.seller_nav_profit) {
                startActivity(new Intent(this, SellerProfitActivity.class));
                return true;
            }
            if (id == R.id.seller_nav_profile) {
                startActivity(new Intent(this, SellerProfileActivity.class));
                return true;
            }
            return false;
        });
        bottomNav.setOnItemReselectedListener(item -> {
            if (item.getItemId() == R.id.seller_nav_home) {
                scroll.smoothScrollTo(0, 0);
            }
        });

        String scrollTo = getIntent() == null ? null : getIntent().getStringExtra(EXTRA_SCROLL_TO);
        if (SCROLL_TO_ORDERS.equals(scrollTo)) {
            bottomNav.setSelectedItemId(R.id.seller_nav_my_orders);
        } else {
            bottomNav.setSelectedItemId(R.id.seller_nav_home);
        }
    }

    private void acceptOrder(View button, int orderNumber) {
        Toast.makeText(this, "Order " + orderNumber + " accepted", Toast.LENGTH_SHORT).show();
        View row = findRowForOrder(button);
        if (row != null) {
            row.setVisibility(View.GONE);
        }
    }

    private void rejectOrder(View button, int orderNumber) {
        Toast.makeText(this, "Order " + orderNumber + " rejected", Toast.LENGTH_SHORT).show();
        View row = findRowForOrder(button);
        if (row != null) {
            row.setVisibility(View.GONE);
        }
    }

    private View findRowForOrder(View child) {
        View current = child;
        for (int i = 0; i < 6 && current != null; i++) {
            Object tag = current.getTag();
            if (tag != null && "order_row".equals(tag)) {
                return current;
            }
            current = (View) current.getParent();
        }
        return null;
    }

    private void showEditCakeDialog(View card, TextView nameView, TextView priceView, TextView descView) {
        View view = getLayoutInflater().inflate(R.layout.dialog_seller_post_cake, null);
        EditText name = view.findViewById(R.id.inputCakeName);
        EditText price = view.findViewById(R.id.inputCakePrice);
        EditText desc = view.findViewById(R.id.inputCakeDescription);
        name.setText(nameView.getText());
        price.setText(priceView.getText());
        desc.setText(descView.getText());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.seller_edit_title)
            .setView(view)
            .setPositiveButton(R.string.save, null)
            .setNegativeButton(R.string.cancel, null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = safeText(name);
            String p = safeText(price);
            String description = safeText(desc);

            if (n.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Please enter name and price", Toast.LENGTH_SHORT).show();
                return;
            }

            new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_edit_title)
                .setMessage(R.string.confirm_edit_message)
                .setPositiveButton(R.string.confirm, (confirmDialog, which) -> {
                    nameView.setText(n);
                    priceView.setText(p);
                    descView.setText(description);
                    Toast.makeText(this, "Cake updated", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
        }));

        dialog.show();
    }

    private void confirmDeleteCake(View card, TextView nameView) {
        new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(R.string.confirm_delete_message)
            .setPositiveButton(R.string.delete, (d, which) -> {
                card.setVisibility(View.GONE);
                Toast.makeText(this, "Deleted: " + nameView.getText(), Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    private String safeText(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void filterCakes(
        String query,
        View card1,
        TextView name1,
        View card2,
        TextView name2,
        View card3,
        TextView name3
    ) {
        String q = query == null ? "" : query.trim().toLowerCase();
        if (q.isEmpty()) {
            card1.setVisibility(View.VISIBLE);
            card2.setVisibility(View.VISIBLE);
            card3.setVisibility(View.VISIBLE);
            return;
        }

        card1.setVisibility(matches(name1, q) ? View.VISIBLE : View.GONE);
        card2.setVisibility(matches(name2, q) ? View.VISIBLE : View.GONE);
        card3.setVisibility(matches(name3, q) ? View.VISIBLE : View.GONE);
    }

    private boolean matches(TextView nameView, String q) {
        CharSequence text = nameView.getText();
        return text != null && text.toString().toLowerCase().contains(q);
    }

    private void scrollTo(NestedScrollView scroll, View section) {
        if (scroll == null || section == null) {
            return;
        }
        scroll.post(() -> scroll.smoothScrollTo(0, section.getTop()));
    }

    private static final class SimpleTextWatcher implements TextWatcher {
        private final AfterTextChangedListener listener;

        private SimpleTextWatcher(AfterTextChangedListener listener) {
            this.listener = listener;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            listener.afterTextChanged(s);
        }
    }

    private interface AfterTextChangedListener {
        void afterTextChanged(Editable text);
    }
}
