package com.example.skladenu;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class WarehouseActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_warehouse);
        refreshUI();

        // Навигация
        findViewById(R.id.navDash).setOnClickListener(v -> startActivity(new Intent(this, DashboardActivity.class)));
        findViewById(R.id.navOp).setOnClickListener(v -> startActivity(new Intent(this, OperationsActivity.class)));
        findViewById(R.id.navContacts).setOnClickListener(v -> startActivity(new Intent(this, ContactsActivity.class)));

        findViewById(R.id.addBtn).setOnClickListener(v -> showAddProductDialog());
    }

    private void refreshUI() {
        DataRepository repo = DataRepository.getInstance();

        // 1. Обновление сводки
        TextView tvTotalValue = findViewById(R.id.tvTotalValue);
        if (tvTotalValue != null) {
            tvTotalValue.setText(String.format(Locale.US, "Общая стоимость: %,.0f ₸", repo.getTotalValue()));
        }

        // 2. Обновление счетчиков статусов
        int inStock = 0, lowStock = 0, outOfStock = 0;
        for (DataRepository.Product p : repo.products) {
            if (p.quantity == 0) outOfStock++;
            else if (p.quantity < 5) lowStock++;
            else inStock++;
        }
        
        TextView tvInStock = findViewById(R.id.tvInStockCount);
        if (tvInStock != null) tvInStock.setText(String.valueOf(inStock));
        
        TextView tvLowStock = findViewById(R.id.tvLowStockCount);
        if (tvLowStock != null) tvLowStock.setText(String.valueOf(lowStock));
        
        TextView tvNoStock = findViewById(R.id.tvOutOfStockCount);
        if (tvNoStock != null) tvNoStock.setText(String.valueOf(outOfStock));

        // 3. Динамический список товаров
        LinearLayout container = findViewById(R.id.productContainer);
        if (container != null) {
            container.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(this);

            for (DataRepository.Product product : repo.products) {
                View itemView = inflater.inflate(R.layout.item_product, container, false);
                
                TextView name = itemView.findViewById(R.id.productName);
                TextView info = itemView.findViewById(R.id.productSkuCategory);
                TextView status = itemView.findViewById(R.id.productStatusPrice);
                TextView qty = itemView.findViewById(R.id.productQuantity);

                name.setText(product.name);
                info.setText(String.format("%s • %s", product.sku, product.category));
                qty.setText(product.quantity + "\nшт");

                if (product.quantity == 0) {
                    status.setText("Нет в наличии  " + String.format(Locale.US, "%,.0f ₸", product.price));
                    status.setTextColor(getResources().getColor(R.color.red_negative));
                } else if (product.quantity < 5) {
                    status.setText("Заканчивается  " + String.format(Locale.US, "%,.0f ₸", product.price));
                    status.setTextColor(getResources().getColor(R.color.warning_orange));
                } else {
                    status.setText("В наличии  " + String.format(Locale.US, "%,.0f ₸", product.price));
                    status.setTextColor(getResources().getColor(R.color.green_positive));
                }

                container.addView(itemView);
            }
        }
    }

    private void showAddProductDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null);
        EditText etName = view.findViewById(R.id.etName);
        EditText etCategory = view.findViewById(R.id.etCategory);
        EditText etPrice = view.findViewById(R.id.etPrice);
        EditText etQuantity = view.findViewById(R.id.etQuantity);

        new AlertDialog.Builder(this)
            .setTitle("Новый товар")
            .setView(view)
            .setPositiveButton("Добавить", (dialog, which) -> {
                String name = etName.getText().toString();
                String category = etCategory.getText().toString();
                String priceStr = etPrice.getText().toString();
                String qtyStr = etQuantity.getText().toString();

                if (!name.isEmpty() && !priceStr.isEmpty() && !qtyStr.isEmpty()) {
                    double price = Double.parseDouble(priceStr);
                    int qty = Integer.parseInt(qtyStr);
                    String sku = "NEW-" + System.currentTimeMillis() % 10000;
                    
                    DataRepository.getInstance().products.add(0, new DataRepository.Product(name, sku, category, price, qty));
                    refreshUI();
                    Toast.makeText(this, "Товар добавлен", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Отмена", null)
            .show();
    }
}