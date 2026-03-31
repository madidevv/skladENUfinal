package com.example.skladenu;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OperationsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_operations);
        refreshUI();

        // Навигация
        findViewById(R.id.navDash).setOnClickListener(v -> startActivity(new Intent(this, DashboardActivity.class)));
        findViewById(R.id.navSklad).setOnClickListener(v -> startActivity(new Intent(this, WarehouseActivity.class)));
        findViewById(R.id.navContacts).setOnClickListener(v -> startActivity(new Intent(this, ContactsActivity.class)));

        findViewById(R.id.addOpBtn).setOnClickListener(v -> showAddOperationDialog());
    }

    private void refreshUI() {
        DataRepository repo = DataRepository.getInstance();

        // Сводка
        TextView tvSales = findViewById(R.id.tvTotalSales);
        TextView tvPurchases = findViewById(R.id.tvTotalPurchases);
        
        if (tvSales != null) tvSales.setText(String.format(Locale.US, "%,.1fM ₸", repo.getTotalIncome() / 1000000.0));
        if (tvPurchases != null) tvPurchases.setText(String.format(Locale.US, "%,.1fM ₸", repo.getTotalExpenses() / 1000000.0));

        // Список операций
        LinearLayout container = findViewById(R.id.operationsContainer);
        if (container != null) {
            container.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(this);

            for (DataRepository.Operation op : repo.operations) {
                View itemView = inflater.inflate(R.layout.item_operation, container, false);
                
                TextView contact = itemView.findViewById(R.id.opContactName);
                TextView details = itemView.findViewById(R.id.opDetails);
                TextView amount = itemView.findViewById(R.id.opAmount);
                TextView date = itemView.findViewById(R.id.opDate);
                ImageView icon = itemView.findViewById(R.id.opIcon);

                contact.setText(op.contactName);
                details.setText(op.productName);
                date.setText(op.date);

                if (op.type.equals("Sale")) {
                    amount.setText(String.format(Locale.US, "+%,.0f ₸", op.amount));
                    amount.setTextColor(getResources().getColor(R.color.green_positive));
                    icon.setImageResource(android.R.drawable.ic_menu_send);
                    icon.setColorFilter(getResources().getColor(R.color.green_positive));
                } else {
                    amount.setText(String.format(Locale.US, "-%,.0f ₸", op.amount));
                    amount.setTextColor(getResources().getColor(R.color.accent_blue));
                    icon.setImageResource(android.R.drawable.stat_notify_sync);
                    icon.setColorFilter(getResources().getColor(R.color.accent_blue));
                }

                container.addView(itemView);
            }
        }
    }

    private void showAddOperationDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_operation, null);
        Spinner spType = view.findViewById(R.id.spType);
        EditText etContact = view.findViewById(R.id.etContact);
        EditText etProduct = view.findViewById(R.id.etProduct);
        EditText etAmount = view.findViewById(R.id.etAmount);

        String[] types = {"Продажа (Sale)", "Закупка (Purchase)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);

        new AlertDialog.Builder(this)
            .setTitle("Новая операция")
            .setView(view)
            .setPositiveButton("Добавить", (dialog, which) -> {
                String contact = etContact.getText().toString();
                String product = etProduct.getText().toString();
                String amountStr = etAmount.getText().toString();
                String type = spType.getSelectedItemPosition() == 0 ? "Sale" : "Purchase";

                if (!contact.isEmpty() && !product.isEmpty() && !amountStr.isEmpty()) {
                    double amount = Double.parseDouble(amountStr);
                    String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                    
                    DataRepository.getInstance().operations.add(0, new DataRepository.Operation(contact, product, date, type, amount));
                    refreshUI();
                    Toast.makeText(this, "Операция добавлена", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Отмена", null)
            .show();
    }
}