package com.example.jomer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class SellerOrderReviewActivity extends AppCompatActivity {
    private TextView txtTitle;
    private TextView txtProductName;
    private TextView txtCategory;
    private TextView txtMessage;
    private TextView txtAddOns;
    private TextView txtQuantity;
    private TextView txtUnitPrice;
    private TextView txtCoupon;
    private TextView txtPricePerQty;
    private TextView txtTotal;
    private TextView txtCustomerName;
    private TextView txtCustomerAddress;
    private TextView txtGender;
    private TextView txtContact;
    private TextInputLayout layoutDeliveryReason;
    private TextInputEditText inputDeliveryReason;
    private View btnPrimary;
    private View btnSecondary;

    private String orderId;
    private String mode;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_order_review);

        txtTitle = findViewById(R.id.txtTitle);
        txtProductName = findViewById(R.id.txtProductName);
        txtCategory = findViewById(R.id.txtCategory);
        txtMessage = findViewById(R.id.txtMessage);
        txtAddOns = findViewById(R.id.txtAddOns);
        txtQuantity = findViewById(R.id.txtQuantity);
        txtUnitPrice = findViewById(R.id.txtUnitPrice);
        txtCoupon = findViewById(R.id.txtCoupon);
        txtPricePerQty = findViewById(R.id.txtPricePerQty);
        txtTotal = findViewById(R.id.txtTotal);
        txtCustomerName = findViewById(R.id.txtCustomerName);
        txtCustomerAddress = findViewById(R.id.txtCustomerAddress);
        txtGender = findViewById(R.id.txtGender);
        txtContact = findViewById(R.id.txtContact);
        layoutDeliveryReason = findViewById(R.id.layoutDeliveryReason);
        inputDeliveryReason = findViewById(R.id.inputDeliveryReason);
        btnPrimary = findViewById(R.id.btnPrimary);
        btnSecondary = findViewById(R.id.btnSecondary);

        Intent intent = getIntent();
        orderId = intent == null ? null : intent.getStringExtra(SellerOrdersActivity.EXTRA_ORDER_ID);
        mode = intent == null ? null : intent.getStringExtra(SellerOrdersActivity.EXTRA_REVIEW_MODE);

        SellerOrdersActivity.Order order = buildOrderFromIntent(intent);
        bind(order);

        setupButtons(order);
    }

    private void setupButtons(SellerOrdersActivity.Order order) {
        String safeMode = mode == null ? "" : mode;

        if (SellerOrdersActivity.MODE_INCOMING.equals(safeMode)) {
            setButtonText(btnPrimary, R.string.accept);
            setButtonText(btnSecondary, R.string.reject);
            btnPrimary.setOnClickListener(v -> finishWithAction(order.id, SellerOrdersActivity.ACTION_ACCEPT, null));
            btnSecondary.setOnClickListener(v -> openRejectModal(order.id));
            setVisible(btnSecondary, true);
            return;
        }

        if (SellerOrdersActivity.MODE_READY_TO_SHIP.equals(safeMode)) {
            setButtonText(btnPrimary, R.string.yes);
            setButtonText(btnSecondary, R.string.no);
            btnPrimary.setOnClickListener(v -> finishWithAction(order.id, SellerOrdersActivity.ACTION_READY_TO_SHIP_YES, null));
            btnSecondary.setOnClickListener(v -> finishWithAction(order.id, SellerOrdersActivity.ACTION_READY_TO_SHIP_NO, null));
            setVisible(btnSecondary, true);
            return;
        }

        setButtonText(btnPrimary, R.string.close);
        btnPrimary.setOnClickListener(v -> finish());
        setVisible(btnSecondary, false);

        if (layoutDeliveryReason != null) {
            if (SellerOrdersActivity.MODE_VIEW.equals(safeMode) || (order.deliveryReason != null && !order.deliveryReason.trim().isEmpty())) {
                layoutDeliveryReason.setVisibility(View.VISIBLE);
                inputDeliveryReason.setText(order.deliveryReason);
            }
        }
    }

    private void bind(SellerOrdersActivity.Order order) {
        if (txtTitle != null) {
            if ("incoming".equals(mode)) {
                txtTitle.setText(R.string.order_review_title);
            } else if ("ready_to_ship".equals(mode)) {
                txtTitle.setText(R.string.ready_to_ship_review_title);
            } else {
                txtTitle.setText(R.string.order_details_title);
            }
        }

        txtProductName.setText(order.productName);
        txtCategory.setText(order.category);
        txtMessage.setText(getString(R.string.label_message_value_format, safe(order.message)));
        txtAddOns.setText(getString(R.string.label_add_ons_value_format, safe(order.addOns)));
        txtQuantity.setText(getString(R.string.label_quantity_value_format, order.quantity));

        double unitPrice = order.unitPrice;
        double usedUnitPrice = order.getUnitPrice();
        txtUnitPrice.setText(getString(R.string.label_unit_price_value_format, formatCurrency(usedUnitPrice)));

        if (order.couponCode != null && !order.couponCode.trim().isEmpty() && order.discountedUnitPrice > 0) {
            txtCoupon.setVisibility(View.VISIBLE);
            txtCoupon.setText(getString(
                R.string.label_coupon_discount_value_format,
                order.couponCode.trim(),
                formatCurrency(unitPrice),
                formatCurrency(order.discountedUnitPrice)
            ));
        } else {
            txtCoupon.setVisibility(View.GONE);
        }

        double pricePerQuantity = usedUnitPrice;
        double totalPrice = usedUnitPrice * order.quantity;
        txtPricePerQty.setText(getString(R.string.label_price_per_quantity_value_format, formatCurrency(pricePerQuantity)));
        txtTotal.setText(getString(R.string.label_total_price_value_format, formatCurrency(totalPrice)));

        txtCustomerName.setText(getString(R.string.label_customer_name_value_format, order.customerName));
        txtCustomerAddress.setText(getString(R.string.label_address_value_format, order.address));
        txtGender.setText(getString(R.string.label_gender_value_format, order.gender));
        txtContact.setText(getString(R.string.label_contact_value_format, order.contact));
    }

    private void openRejectModal(String orderId) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(getString(R.string.reject_reason_hint));
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        layout.setBoxCornerRadii(18f, 18f, 18f, 18f);

        TextInputEditText input = new TextInputEditText(this);
        input.setMinLines(2);
        input.setMaxLines(4);
        layout.addView(input);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.reject_title)
            .setView(layout)
            .setPositiveButton(R.string.confirm, null)
            .setNegativeButton(R.string.cancel, null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String reason = input.getText() == null ? "" : input.getText().toString().trim();
            finishWithAction(orderId, SellerOrdersActivity.ACTION_REJECT, reason);
        }));

        dialog.show();
    }

    private void finishWithAction(String orderId, String action, @Nullable String reason) {
        Intent data = new Intent()
            .putExtra(SellerOrdersActivity.EXTRA_ORDER_ID, orderId)
            .putExtra(SellerOrdersActivity.EXTRA_REVIEW_ACTION, action);
        if (reason != null) {
            data.putExtra(SellerOrdersActivity.EXTRA_REJECT_REASON, reason);
        }
        setResult(RESULT_OK, data);
        finish();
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

    private static String safe(String v) {
        return v == null || v.trim().isEmpty() ? "—" : v.trim();
    }

    private static String formatCurrency(double value) {
        return String.format(Locale.US, "₱%.2f", value);
    }

    private SellerOrdersActivity.Order buildOrderFromIntent(@Nullable Intent intent) {
        if (intent == null) {
            return fallbackOrder();
        }
        String id = intent.getStringExtra(SellerOrdersActivity.EXTRA_ORDER_ID);
        String productName = intent.getStringExtra(SellerOrdersActivity.EXTRA_PRODUCT_NAME);
        String category = intent.getStringExtra(SellerOrdersActivity.EXTRA_CATEGORY);
        String message = intent.getStringExtra(SellerOrdersActivity.EXTRA_MESSAGE);
        String addOns = intent.getStringExtra(SellerOrdersActivity.EXTRA_ADD_ONS);
        int quantity = intent.getIntExtra(SellerOrdersActivity.EXTRA_QUANTITY, 1);
        double unitPrice = intent.getDoubleExtra(SellerOrdersActivity.EXTRA_UNIT_PRICE, 35.00);
        String couponCode = intent.getStringExtra(SellerOrdersActivity.EXTRA_COUPON_CODE);
        double discountedUnitPrice = intent.getDoubleExtra(SellerOrdersActivity.EXTRA_DISCOUNTED_UNIT_PRICE, 0.0);
        String customerName = intent.getStringExtra(SellerOrdersActivity.EXTRA_CUSTOMER_NAME);
        String address = intent.getStringExtra(SellerOrdersActivity.EXTRA_ADDRESS);
        String gender = intent.getStringExtra(SellerOrdersActivity.EXTRA_GENDER);
        String contact = intent.getStringExtra(SellerOrdersActivity.EXTRA_CONTACT);
        String deliveryReason = intent.getStringExtra(SellerOrdersActivity.EXTRA_DELIVERY_REASON);

        SellerOrdersActivity.Order order = new SellerOrdersActivity.Order(
            id == null ? "unknown" : id,
            productName == null ? "—" : productName,
            category == null ? "—" : category,
            message == null ? "" : message,
            addOns == null ? "" : addOns,
            Math.max(1, quantity),
            unitPrice,
            couponCode == null ? "" : couponCode,
            discountedUnitPrice,
            customerName == null ? "—" : customerName,
            address == null ? "—" : address,
            gender == null ? "—" : gender,
            contact == null ? "—" : contact
        );
        order.deliveryReason = deliveryReason == null ? "" : deliveryReason;
        return order;
    }

    private SellerOrdersActivity.Order fallbackOrder() {
        return new SellerOrdersActivity.Order(
            orderId == null ? "unknown" : orderId,
            getString(R.string.treat_red_velvet),
            getString(R.string.category_birthday_plain),
            "—",
            "—",
            1,
            35.00,
            "",
            0.0,
            "—",
            "—",
            "—",
            "—"
        );
    }
}
