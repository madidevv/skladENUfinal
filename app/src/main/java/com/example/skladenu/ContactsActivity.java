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
import java.util.Locale;

public class ContactsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);
        refreshUI();

        findViewById(R.id.navDash).setOnClickListener(v -> startActivity(new Intent(this, DashboardActivity.class)));
        findViewById(R.id.navSklad).setOnClickListener(v -> startActivity(new Intent(this, WarehouseActivity.class)));
        findViewById(R.id.navOp).setOnClickListener(v -> startActivity(new Intent(this, OperationsActivity.class)));

        findViewById(R.id.addContactBtn).setOnClickListener(v -> showAddContactDialog());
    }

    private void refreshUI() {
        DataRepository repo = DataRepository.getInstance();

        // Статистика
        int suppliers = 0, buyers = 0;
        for (DataRepository.Contact c : repo.contacts) {
            if (c.type.equals("Supplier")) suppliers++;
            else buyers++;
        }
        
        TextView tvSuppliers = findViewById(R.id.tvSuppliersCount);
        TextView tvBuyers = findViewById(R.id.tvBuyersCount);
        if (tvSuppliers != null) tvSuppliers.setText(String.valueOf(suppliers));
        if (tvBuyers != null) tvBuyers.setText(String.valueOf(buyers));

        // Список
        LinearLayout container = findViewById(R.id.contactsContainer);
        if (container != null) {
            container.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(this);

            for (DataRepository.Contact contact : repo.contacts) {
                View itemView = inflater.inflate(R.layout.item_contact, container, false);
                
                TextView name = itemView.findViewById(R.id.contactName);
                TextView person = itemView.findViewById(R.id.contactPerson);
                TextView stats = itemView.findViewById(R.id.contactDealsAmount);
                ImageView icon = itemView.findViewById(R.id.contactIcon);

                name.setText(contact.name);
                person.setText(contact.person);
                stats.setText(String.format(Locale.US, "%d сделок • %,.1fM ₸", contact.deals, contact.totalAmount / 1000000.0));

                if (contact.type.equals("Supplier")) {
                    icon.setImageResource(android.R.drawable.ic_menu_myplaces);
                    icon.setColorFilter(getResources().getColor(R.color.accent_blue));
                    stats.setTextColor(getResources().getColor(R.color.accent_blue));
                } else {
                    icon.setImageResource(android.R.drawable.ic_menu_agenda);
                    icon.setColorFilter(getResources().getColor(R.color.green_positive));
                    stats.setTextColor(getResources().getColor(R.color.green_positive));
                }

                container.addView(itemView);
            }
        }
    }

    private void showAddContactDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        EditText etName = view.findViewById(R.id.etContactName);
        EditText etPerson = view.findViewById(R.id.etContactPerson);
        Spinner spType = view.findViewById(R.id.spContactType);

        String[] types = {"Поставщик (Supplier)", "Покупатель (Buyer)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);

        new AlertDialog.Builder(this)
            .setTitle("Новый контакт")
            .setView(view)
            .setPositiveButton("Добавить", (dialog, which) -> {
                String name = etName.getText().toString();
                String person = etPerson.getText().toString();
                String type = spType.getSelectedItemPosition() == 0 ? "Supplier" : "Buyer";

                if (!name.isEmpty() && !person.isEmpty()) {
                    DataRepository.getInstance().contacts.add(0, new DataRepository.Contact(name, person, type, 0, 0));
                    refreshUI();
                    Toast.makeText(this, "Контакт добавлен", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Отмена", null)
            .show();
    }
}