package com.example.jomer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Locale;

public class SellerMyCakesActivity extends AppCompatActivity {
    private final ArrayList<Cake> cakes = new ArrayList<>();
    private LinearLayout listContainer;
    private TextInputEditText searchInput;
    private String currentQuery = "";
    private String currentCategoryFilter = "";

    private ImageView pendingImageView;
    private Uri pendingImageUri;
    private final ActivityResultLauncher<String> pickImageLauncher =
        registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri == null) {
                return;
            }
            pendingImageUri = uri;
            if (pendingImageView != null) {
                pendingImageView.setImageURI(uri);
            }
        });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_my_cakes);

        listContainer = findViewById(R.id.listMyCakes);
        searchInput = findViewById(R.id.inputSearchMyCakes);

        seedSampleCakes();
        renderList();

        if (searchInput != null) {
            searchInput.addTextChangedListener(new SimpleTextWatcher(text -> {
                currentQuery = text == null ? "" : text.toString();
                renderList();
            }));
        }

        View btnFilter = findViewById(R.id.btnFilterCategory);
        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> openCategoryFilterDialog());
        }

        findViewById(R.id.btnAddCake).setOnClickListener(v -> openAddEditDialog(-1));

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
                startActivity(new Intent(this, SellerProfileActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
                return true;
            }
            return false;
        });
        bottomNav.setSelectedItemId(R.id.seller_nav_my_cakes);
    }

    private void seedSampleCakes() {
        cakes.clear();
        cakes.add(new Cake(
            getString(R.string.treat_red_velvet),
            getString(R.string.category_birthday_plain),
            getString(R.string.seller_cake_desc_1),
            "₱35.00",
            "",
            "",
            null,
            true
        ));
        cakes.add(new Cake(
            getString(R.string.treat_chocolate),
            getString(R.string.category_pastries_plain),
            getString(R.string.seller_cake_desc_2),
            "₱32.00",
            "₱29.00",
            "SAVE3",
            null,
            false
        ));
        cakes.add(new Cake(
            getString(R.string.treat_strawberry),
            getString(R.string.category_wedding_plain),
            getString(R.string.seller_cake_desc_3),
            "₱38.00",
            "",
            "",
            null,
            true
        ));
    }

    private void renderList() {
        if (listContainer == null) {
            return;
        }
        listContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        String q = currentQuery == null ? "" : currentQuery.trim().toLowerCase(Locale.US);
        for (int index = 0; index < cakes.size(); index++) {
            Cake cake = cakes.get(index);
            if (!matchesCategory(cake) || !matchesQuery(cake, q)) {
                continue;
            }
            View card = inflater.inflate(R.layout.item_seller_cake_card, listContainer, false);
            bindCakeCard(card, cake, index);
            listContainer.addView(card);
        }

        if (listContainer.getChildCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_cakes_found);
            empty.setTextColor(getColor(R.color.cake_primary_muted));
            empty.setTextSize(13f);
            empty.setPadding(6, 18, 6, 18);
            listContainer.addView(empty);
        }
    }

    private boolean matchesQuery(Cake cake, String q) {
        if (q.isEmpty()) {
            return true;
        }
        return safeLower(cake.name).contains(q)
            || safeLower(cake.category).contains(q)
            || safeLower(cake.couponCode).contains(q);
    }

    private boolean matchesCategory(Cake cake) {
        if (currentCategoryFilter == null || currentCategoryFilter.trim().isEmpty()) {
            return true;
        }
        return cake.category != null && cake.category.equalsIgnoreCase(currentCategoryFilter.trim());
    }

    private void openCategoryFilterDialog() {
        String[] categories = getResources().getStringArray(R.array.seller_cake_categories);
        String[] options = new String[categories.length + 1];
        options[0] = getString(R.string.filter_all_categories);
        System.arraycopy(categories, 0, options, 1, categories.length);

        int checked = 0;
        if (currentCategoryFilter != null && !currentCategoryFilter.trim().isEmpty()) {
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equalsIgnoreCase(currentCategoryFilter.trim())) {
                    checked = i + 1;
                    break;
                }
            }
        }

        new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.filter_category_title)
            .setSingleChoiceItems(options, checked, (dialog, which) -> {
                if (which == 0) {
                    currentCategoryFilter = "";
                } else {
                    currentCategoryFilter = options[which];
                }
                renderList();
                dialog.dismiss();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    private void bindCakeCard(View card, Cake cake, int index) {
        ImageView img = card.findViewById(R.id.imgCake);
        Chip chip = card.findViewById(R.id.chipStatus);
        TextView name = card.findViewById(R.id.txtName);
        TextView category = card.findViewById(R.id.txtCategory);
        TextView desc = card.findViewById(R.id.txtDesc);
        TextView price = card.findViewById(R.id.txtPrice);
        TextView discount = card.findViewById(R.id.txtDiscount);
        TextView coupon = card.findViewById(R.id.txtCoupon);

        name.setText(cake.name);
        category.setText(cake.category);
        desc.setText(cake.description);
        price.setText(getString(R.string.label_price_value_format, cake.price));

        if (cake.discountPrice != null && !cake.discountPrice.trim().isEmpty()) {
            discount.setVisibility(View.VISIBLE);
            discount.setText(getString(R.string.label_discount_value_format, cake.discountPrice));
        } else {
            discount.setVisibility(View.GONE);
        }

        if (cake.couponCode != null && !cake.couponCode.trim().isEmpty()) {
            coupon.setVisibility(View.VISIBLE);
            coupon.setText(getString(R.string.label_coupon_value_format, cake.couponCode));
        } else {
            coupon.setVisibility(View.GONE);
        }

        if (cake.isNew) {
            chip.setText(R.string.label_new);
            chip.setChipBackgroundColorResource(R.color.cake_accent_green);
            chip.setTextColor(getColor(android.R.color.white));
        } else {
            chip.setText(R.string.label_old);
            chip.setChipBackgroundColorResource(R.color.cake_primary_muted);
            chip.setTextColor(getColor(android.R.color.white));
        }

        if (cake.imageUri != null) {
            img.setImageURI(Uri.parse(cake.imageUri));
        } else {
            img.setImageResource(R.drawable.img_treat_red_velvet);
        }

        card.findViewById(R.id.btnEdit).setOnClickListener(v -> openAddEditDialog(index));
        card.findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete(index));
    }

    private void openAddEditDialog(int index) {
        boolean isEdit = index >= 0 && index < cakes.size();
        Cake existing = isEdit ? cakes.get(index) : null;

        View view = getLayoutInflater().inflate(R.layout.dialog_seller_add_edit_cake, null);
        TextInputEditText inputName = view.findViewById(R.id.inputProductName);
        MaterialAutoCompleteTextView inputCategory = view.findViewById(R.id.inputCategory);
        TextInputEditText inputDesc = view.findViewById(R.id.inputDescription);
        TextInputEditText inputPrice = view.findViewById(R.id.inputPrice);
        TextInputEditText inputDiscount = view.findViewById(R.id.inputDiscountPrice);
        TextInputEditText inputCoupon = view.findViewById(R.id.inputCouponCode);
        SwitchMaterial switchIsNew = view.findViewById(R.id.switchIsNew);
        ImageView imgPreview = view.findViewById(R.id.imgPreview);
        View btnPickImage = view.findViewById(R.id.btnPickImage);

        setupCategoryDropdown(inputCategory);

        pendingImageView = imgPreview;
        pendingImageUri = null;

        if (isEdit) {
            inputName.setText(existing.name);
            inputCategory.setText(existing.category, false);
            inputDesc.setText(existing.description);
            inputPrice.setText(existing.price);
            inputDiscount.setText(existing.discountPrice);
            inputCoupon.setText(existing.couponCode);
            switchIsNew.setChecked(existing.isNew);
            if (existing.imageUri != null) {
                imgPreview.setImageURI(Uri.parse(existing.imageUri));
            }
        }

        btnPickImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
            .setTitle(isEdit ? R.string.edit_cake : R.string.add_cake)
            .setView(view)
            .setPositiveButton(R.string.save, null)
            .setNegativeButton(R.string.cancel, null)
            .create();

        dialog.setOnDismissListener(d -> {
            pendingImageView = null;
            pendingImageUri = null;
        });

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Cake draft = buildDraftCake(
                safeText(inputName),
                safeText(inputCategory),
                safeText(inputDesc),
                safeText(inputPrice),
                safeText(inputDiscount),
                safeText(inputCoupon),
                switchIsNew.isChecked(),
                pendingImageUri == null ? (isEdit ? existing.imageUri : null) : pendingImageUri.toString()
            );

            String validationError = validate(draft);
            if (validationError != null) {
                Toast.makeText(this, validationError, Toast.LENGTH_SHORT).show();
                return;
            }

            showConfirmSave(isEdit, draft, () -> {
                if (isEdit) {
                    cakes.set(index, draft);
                } else {
                    cakes.add(0, draft);
                }
                renderList();
                dialog.dismiss();
            });
        }));

        dialog.show();
    }

    private void confirmDelete(int index) {
        if (index < 0 || index >= cakes.size()) {
            return;
        }
        Cake cake = cakes.get(index);
        new MaterialAlertDialogBuilder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(getString(R.string.confirm_delete_cake_message_format, cake.name))
            .setPositiveButton(R.string.delete, (d, which) -> {
                cakes.remove(index);
                renderList();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    private void showConfirmSave(boolean isEdit, Cake cake, Runnable onConfirm) {
        int title = isEdit ? R.string.confirm_edit_title : R.string.confirm_add_title;
        int message = isEdit ? R.string.confirm_edit_message : R.string.confirm_add_message;
        new MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.confirm, (d, which) -> onConfirm.run())
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    private String validate(Cake cake) {
        if (cake.name.isEmpty()) {
            return "Please enter product name";
        }
        if (cake.category.isEmpty()) {
            return "Please choose a category";
        }
        if (cake.description.isEmpty()) {
            return "Please enter cake description";
        }
        if (cake.price.isEmpty()) {
            return "Please enter cake price";
        }
        return null;
    }

    private Cake buildDraftCake(
        String name,
        String category,
        String description,
        String price,
        String discountPrice,
        String couponCode,
        boolean isNew,
        String imageUri
    ) {
        return new Cake(
            name,
            category,
            description,
            price,
            discountPrice,
            couponCode,
            imageUri,
            isNew
        );
    }

    private void setupCategoryDropdown(MaterialAutoCompleteTextView inputCategory) {
        if (inputCategory == null) {
            return;
        }
        String[] categories = getResources().getStringArray(R.array.seller_cake_categories);
        android.widget.ArrayAdapter<String> adapter =
            new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories);
        inputCategory.setAdapter(adapter);
    }

    private static String safeText(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private static String safeLower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.US);
    }

    private static final class Cake {
        private final String name;
        private final String category;
        private final String description;
        private final String price;
        private final String discountPrice;
        private final String couponCode;
        private final String imageUri;
        private final boolean isNew;

        private Cake(
            String name,
            String category,
            String description,
            String price,
            String discountPrice,
            String couponCode,
            String imageUri,
            boolean isNew
        ) {
            this.name = name;
            this.category = category;
            this.description = description;
            this.price = price;
            this.discountPrice = discountPrice;
            this.couponCode = couponCode;
            this.imageUri = imageUri;
            this.isNew = isNew;
        }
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
