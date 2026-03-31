package com.example.skladenu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        DataRepository repo = DataRepository.getInstance();

        // 1. Динамическая дата
        TextView dateText = findViewById(R.id.currentDate);
        if (dateText != null) {
            String date = new SimpleDateFormat("MMMM yyyy", new Locale("ru")).format(new Date());
            dateText.setText(date.substring(0, 1).toUpperCase() + date.substring(1));
        }

        // 2. СИНХРОНИЗИРОВАННЫЕ ДАННЫЕ
        TextView tvStock = findViewById(R.id.tvTotalStock);
        if (tvStock != null) tvStock.setText(String.valueOf(repo.getTotalStock()));

        TextView tvTotalOps = findViewById(R.id.tvTotalOps);
        if (tvTotalOps != null) tvTotalOps.setText(String.valueOf(repo.operations.size()));

        TextView tvIncome = findViewById(R.id.tvIncome);
        if (tvIncome != null) {
            double income = repo.getTotalIncome();
            if (income >= 1000000) {
                tvIncome.setText(String.format(Locale.US, "%.1fM ₸", income / 1000000.0));
            } else {
                tvIncome.setText(String.format(Locale.US, "%,.0f ₸", income));
            }
        }

        TextView tvExpenses = findViewById(R.id.tvExpenses);
        if (tvExpenses != null) {
            double expenses = repo.getTotalExpenses();
            if (expenses >= 1000000) {
                tvExpenses.setText(String.format(Locale.US, "%.1fM ₸", expenses / 1000000.0));
            } else {
                tvExpenses.setText(String.format(Locale.US, "%,.0f ₸", expenses));
            }
        }

        TextView tvProfit = findViewById(R.id.tvProfit);
        if (tvProfit != null) {
            double profit = repo.getTotalIncome() - repo.getTotalExpenses();
            if (Math.abs(profit) >= 1000000) {
                tvProfit.setText(String.format(Locale.US, "%.1fM ₸", profit / 1000000.0));
            } else {
                tvProfit.setText(String.format(Locale.US, "%,.0f ₸", profit));
            }
            if (profit < 0) tvProfit.setTextColor(getResources().getColor(R.color.red_negative));
            else tvProfit.setTextColor(getResources().getColor(R.color.green_positive));
        }

        // 3. Навигация
        findViewById(R.id.navSklad).setOnClickListener(v -> startActivity(new Intent(this, WarehouseActivity.class)));
        findViewById(R.id.navOp).setOnClickListener(v -> startActivity(new Intent(this, OperationsActivity.class)));
        findViewById(R.id.navContacts).setOnClickListener(v -> startActivity(new Intent(this, ContactsActivity.class)));

        findViewById(R.id.statOstatok).setOnClickListener(v -> startActivity(new Intent(this, WarehouseActivity.class)));
        findViewById(R.id.statOperations).setOnClickListener(v -> startActivity(new Intent(this, OperationsActivity.class)));
        
        findViewById(R.id.notificationBtn).setOnClickListener(v -> {
            Toast.makeText(this, "Новых уведомлений пока нет", Toast.LENGTH_SHORT).show();
        });
    }
}