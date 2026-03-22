package com.example.jomer;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Locale;

public class SellerOrdersActivity extends AppCompatActivity {
    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_REVIEW_MODE = "extra_review_mode";
    public static final String EXTRA_REVIEW_ACTION = "extra_review_action";
    public static final String EXTRA_REJECT_REASON = "extra_reject_reason";

    public static final String EXTRA_PRODUCT_NAME = "extra_product_name";
    public static final String EXTRA_CATEGORY = "extra_category";
    public static final String EXTRA_MESSAGE = "extra_message";
    public static final String EXTRA_ADD_ONS = "extra_add_ons";
    public static final String EXTRA_QUANTITY = "extra_quantity";
    public static final String EXTRA_UNIT_PRICE = "extra_unit_price";
    public static final String EXTRA_COUPON_CODE = "extra_coupon_code";
    public static final String EXTRA_DISCOUNTED_UNIT_PRICE = "extra_discounted_unit_price";
    public static final String EXTRA_CUSTOMER_NAME = "extra_customer_name";
    public static final String EXTRA_ADDRESS = "extra_address";
    public static final String EXTRA_GENDER = "extra_gender";
    public static final String EXTRA_CONTACT = "extra_contact";
    public static final String EXTRA_DELIVERY_REASON = "extra_delivery_reason";

    public static final String MODE_INCOMING = "incoming";
    public static final String MODE_READY_TO_SHIP = "ready_to_ship";
    public static final String MODE_VIEW = "view";

    public static final String ACTION_ACCEPT = "accept";
    public static final String ACTION_REJECT = "reject";
    public static final String ACTION_READY_TO_SHIP_YES = "ready_to_ship_yes";
    public static final String ACTION_READY_TO_SHIP_NO = "ready_to_ship_no";

    private TabLayout tabLayout;
    private LinearLayout listIncoming;
    private LinearLayout listAccepted;
    private LinearLayout listToDeliver;
    private LinearLayout listDelivered;
    private LinearLayout listFailed;

    private final ArrayList<Order> incoming = new ArrayList<>();
    private final ArrayList<Order> accepted = new ArrayList<>();
    private final ArrayList<Order> toDeliver = new ArrayList<>();
    private final ArrayList<Order> delivered = new ArrayList<>();
    private final ArrayList<Order> failed = new ArrayList<>();

    private final ActivityResultLauncher<Intent> reviewLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getData() == null) {
                return;
            }
            String orderId = result.getData().getStringExtra(EXTRA_ORDER_ID);
            String action = result.getData().getStringExtra(EXTRA_REVIEW_ACTION);
            String rejectReason = result.getData().getStringExtra(EXTRA_REJECT_REASON);
            if (orderId == null || action == null) {
                return;
            }
            handleReviewResult(orderId, action, rejectReason);
        });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_orders);

        tabLayout = findViewById(R.id.tabOrders);
        listIncoming = findViewById(R.id.listIncoming);
        listAccepted = findViewById(R.id.listAccepted);
        listToDeliver = findViewById(R.id.listToDeliver);
        listDelivered = findViewById(R.id.listDelivered);
        listFailed = findViewById(R.id.listFailed);

        seedSampleOrders();
        setupTabs();
        renderAll();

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
                startActivity(new Intent(this, SellerProfileActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
                return true;
            }
            return false;
        });
        bottomNav.setSelectedItemId(R.id.seller_nav_my_orders);
    }

    private void setupTabs() {
        if (tabLayout == null) {
            return;
        }
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_incoming));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_accepted));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_to_deliver));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_delivered));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_failed));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                showTab(tab == null ? 0 : tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        showTab(0);
    }

    private void showTab(int index) {
        setVisible(listIncoming, index == 0);
        setVisible(listAccepted, index == 1);
        setVisible(listToDeliver, index == 2);
        setVisible(listDelivered, index == 3);
        setVisible(listFailed, index == 4);
    }

    private void renderAll() {
        renderList(listIncoming, incoming, ListMode.INCOMING);
        renderList(listAccepted, accepted, ListMode.ACCEPTED);
        renderList(listToDeliver, toDeliver, ListMode.TO_DELIVER);
        renderList(listDelivered, delivered, ListMode.DELIVERED);
        renderList(listFailed, failed, ListMode.FAILED);
    }

    private void renderList(LinearLayout container, ArrayList<Order> orders, ListMode mode) {
        if (container == null) {
            return;
        }
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Order order : orders) {
            View card = inflater.inflate(R.layout.item_seller_order_card, container, false);
            bindOrderCard(card, order, mode);
            container.addView(card);
        }

        if (container.getChildCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_orders_found);
            empty.setTextColor(getColor(R.color.cake_primary_muted));
            empty.setTextSize(13f);
            empty.setPadding(6, 18, 6, 18);
            container.addView(empty);
        }
    }

    private void bindOrderCard(View card, Order order, ListMode mode) {
        TextView productName = card.findViewById(R.id.txtProductName);
        TextView category = card.findViewById(R.id.txtCategory);
        TextView quantity = card.findViewById(R.id.txtQuantity);
        TextView price = card.findViewById(R.id.txtPrice);
        TextView customerName = card.findViewById(R.id.txtCustomerName);
        TextView address = card.findViewById(R.id.txtAddress);
        View btnPrimary = card.findViewById(R.id.btnPrimary);
        View btnSecondary = card.findViewById(R.id.btnSecondary);
        Chip chipStatus = card.findViewById(R.id.chipStatus);

        productName.setText(order.productName);
        category.setText(order.category);
        quantity.setText(getString(R.string.label_quantity_value_format, order.quantity));
        double totalPrice = order.getUnitPrice() * order.quantity;
        price.setText(getString(R.string.label_price_short_value_format, formatCurrency(totalPrice)));
        customerName.setText(getString(R.string.label_customer_name_value_format, order.customerName));
        address.setText(getString(R.string.label_address_value_format, order.address));

        if (mode == ListMode.TO_DELIVER) {
            chipStatus.setVisibility(View.VISIBLE);
            chipStatus.setText(R.string.status_attempting);
            chipStatus.setChipBackgroundColorResource(R.color.cake_primary_muted);
            chipStatus.setTextColor(getColor(android.R.color.white));
        } else if (mode == ListMode.FAILED) {
            chipStatus.setVisibility(View.VISIBLE);
            chipStatus.setText(R.string.status_failed);
            chipStatus.setChipBackgroundColorResource(R.color.cake_primary);
            chipStatus.setTextColor(getColor(android.R.color.white));
        } else {
            chipStatus.setVisibility(View.GONE);
        }

        if (mode == ListMode.INCOMING) {
            setButtonText(btnPrimary, R.string.accept);
            setButtonText(btnSecondary, R.string.reject);
            btnPrimary.setOnClickListener(v -> openReview(order.id, MODE_INCOMING));
            btnSecondary.setOnClickListener(v -> openReview(order.id, MODE_INCOMING));
            setVisible(btnSecondary, true);
            return;
        }

        if (mode == ListMode.ACCEPTED) {
            setButtonText(btnPrimary, R.string.ready_to_ship);
            btnPrimary.setOnClickListener(v -> openReview(order.id, MODE_READY_TO_SHIP));
            setVisible(btnSecondary, false);
            return;
        }

        setButtonText(btnPrimary, R.string.view);
        btnPrimary.setOnClickListener(v -> openReview(order.id, MODE_VIEW));
        setVisible(btnSecondary, false);
    }

    private void openReview(String orderId, String mode) {
        Order order = findOrder(orderId);
        if (order == null) {
            return;
        }
        Intent intent = new Intent(this, SellerOrderReviewActivity.class)
            .putExtra(EXTRA_ORDER_ID, order.id)
            .putExtra(EXTRA_REVIEW_MODE, mode)
            .putExtra(EXTRA_PRODUCT_NAME, order.productName)
            .putExtra(EXTRA_CATEGORY, order.category)
            .putExtra(EXTRA_MESSAGE, order.message)
            .putExtra(EXTRA_ADD_ONS, order.addOns)
            .putExtra(EXTRA_QUANTITY, order.quantity)
            .putExtra(EXTRA_UNIT_PRICE, order.unitPrice)
            .putExtra(EXTRA_COUPON_CODE, order.couponCode)
            .putExtra(EXTRA_DISCOUNTED_UNIT_PRICE, order.discountedUnitPrice)
            .putExtra(EXTRA_CUSTOMER_NAME, order.customerName)
            .putExtra(EXTRA_ADDRESS, order.address)
            .putExtra(EXTRA_GENDER, order.gender)
            .putExtra(EXTRA_CONTACT, order.contact)
            .putExtra(EXTRA_DELIVERY_REASON, order.deliveryReason);
        reviewLauncher.launch(intent);
    }

    private void handleReviewResult(String orderId, String action, @Nullable String rejectReason) {
        if (ACTION_ACCEPT.equals(action)) {
            Order order = removeById(incoming, orderId);
            if (order != null) {
                accepted.add(0, order);
            }
            renderAll();
            return;
        }
        if (ACTION_REJECT.equals(action)) {
            Order order = removeById(incoming, orderId);
            if (order != null) {
                if (rejectReason != null && !rejectReason.trim().isEmpty()) {
                    order.deliveryReason = rejectReason.trim();
                }
            }
            renderAll();
            return;
        }
        if (ACTION_READY_TO_SHIP_YES.equals(action)) {
            Order order = removeById(accepted, orderId);
            if (order != null) {
                toDeliver.add(0, order);
            }
            renderAll();
            return;
        }
        if (ACTION_READY_TO_SHIP_NO.equals(action)) {
            renderAll();
        }
    }

    private static void setButtonText(View view, int textRes) {
        if (view instanceof com.google.android.material.button.MaterialButton) {
            ((com.google.android.material.button.MaterialButton) view).setText(textRes);
        }
    }

    private static void setVisible(View view, boolean visible) {
        if (view == null) {
            return;
        }
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    private Order findOrder(String orderId) {
        Order found = findById(incoming, orderId);
        if (found != null) {
            return found;
        }
        found = findById(accepted, orderId);
        if (found != null) {
            return found;
        }
        found = findById(toDeliver, orderId);
        if (found != null) {
            return found;
        }
        found = findById(delivered, orderId);
        if (found != null) {
            return found;
        }
        return findById(failed, orderId);
    }

    private static Order findById(ArrayList<Order> list, String id) {
        for (Order o : list) {
            if (o.id.equals(id)) {
                return o;
            }
        }
        return null;
    }

    private static Order removeById(ArrayList<Order> list, String id) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(id)) {
                return list.remove(i);
            }
        }
        return null;
    }

    private static String formatCurrency(double value) {
        return String.format(Locale.US, "₱%.2f", value);
    }

    private void seedSampleOrders() {
        incoming.clear();
        accepted.clear();
        toDeliver.clear();
        delivered.clear();
        failed.clear();

        incoming.add(new Order(
            "o-1001",
            getString(R.string.treat_red_velvet),
            getString(R.string.category_birthday_plain),
            "Happy Birthday!",
            "Extra candles",
            1,
            35.00,
            "",
            0.0,
            "Ava Cruz",
            "Quezon City",
            "Female",
            "0917-123-4567"
        ));

        incoming.add(new Order(
            "o-1002",
            getString(R.string.treat_chocolate),
            getString(R.string.category_pastries_plain),
            "No nuts please",
            "Greeting card",
            2,
            32.00,
            "SAVE3",
            29.00,
            "Noah Reyes",
            "Makati City",
            "Male",
            "0999-222-3333"
        ));

        accepted.add(new Order(
            "o-1003",
            getString(R.string.treat_strawberry),
            getString(R.string.category_wedding_plain),
            "Pickup tomorrow 3PM",
            "None",
            1,
            38.00,
            "",
            0.0,
            "Lia Santos",
            "Pasig City",
            "Female",
            "0918-555-7777"
        ));

        toDeliver.add(new Order(
            "o-1004",
            getString(R.string.treat_red_velvet),
            getString(R.string.category_birthday_plain),
            "Ring the bell",
            "Extra candles",
            1,
            35.00,
            "",
            0.0,
            "Ethan Lim",
            "Taguig City",
            "Male",
            "0908-111-2222"
        ));

        delivered.add(new Order(
            "o-1005",
            getString(R.string.treat_chocolate),
            getString(R.string.category_pastries_plain),
            "Office delivery",
            "None",
            1,
            32.00,
            "",
            0.0,
            "Mia Flores",
            "Manila City",
            "Female",
            "0920-888-9999"
        ));

        Order failedOrder = new Order(
            "o-1006",
            getString(R.string.treat_strawberry),
            getString(R.string.category_wedding_plain),
            "Call on arrival",
            "None",
            1,
            38.00,
            "",
            0.0,
            "Kai Dela Cruz",
            "Cavite",
            "Male",
            "0916-000-1212"
        );
        failedOrder.deliveryReason = "Customer unreachable";
        failed.add(failedOrder);
    }

    private enum ListMode {
        INCOMING,
        ACCEPTED,
        TO_DELIVER,
        DELIVERED,
        FAILED
    }

    static final class Order {
        final String id;
        final String productName;
        final String category;
        final String message;
        final String addOns;
        final int quantity;
        final double unitPrice;
        final String couponCode;
        final double discountedUnitPrice;
        final String customerName;
        final String address;
        final String gender;
        final String contact;
        String deliveryReason = "";

        Order(
            String id,
            String productName,
            String category,
            String message,
            String addOns,
            int quantity,
            double unitPrice,
            String couponCode,
            double discountedUnitPrice,
            String customerName,
            String address,
            String gender,
            String contact
        ) {
            this.id = id;
            this.productName = productName;
            this.category = category;
            this.message = message;
            this.addOns = addOns;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.couponCode = couponCode;
            this.discountedUnitPrice = discountedUnitPrice;
            this.customerName = customerName;
            this.address = address;
            this.gender = gender;
            this.contact = contact;
        }

        double getUnitPrice() {
            if (couponCode != null && !couponCode.trim().isEmpty() && discountedUnitPrice > 0) {
                return discountedUnitPrice;
            }
            return unitPrice;
        }
    }
}
