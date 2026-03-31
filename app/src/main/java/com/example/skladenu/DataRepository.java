package com.example.skladenu;

import java.util.ArrayList;
import java.util.List;

public class DataRepository {
    private static DataRepository instance;

    public static synchronized DataRepository getInstance() {
        if (instance == null) {
            instance = new DataRepository();
        }
        return instance;
    }

    // Модели данных
    public static class Product {
        String name, sku, category;
        double price;
        int quantity;
        public Product(String name, String sku, String category, double price, int quantity) {
            this.name = name; this.sku = sku; this.category = category; this.price = price; this.quantity = quantity;
        }
    }

    public static class Operation {
        String contactName, productName, date, type; // type: "Sale" or "Purchase"
        double amount;
        public Operation(String contactName, String productName, String date, String type, double amount) {
            this.contactName = contactName; this.productName = productName; this.date = date; this.type = type; this.amount = amount;
        }
    }

    public static class Contact {
        String name, person, type; // type: "Supplier" or "Buyer"
        int deals;
        double totalAmount;
        public Contact(String name, String person, String type, int deals, double totalAmount) {
            this.name = name; this.person = person; this.type = type; this.deals = deals; this.totalAmount = totalAmount;
        }
    }

    public List<Product> products = new ArrayList<>();
    public List<Operation> operations = new ArrayList<>();
    public List<Contact> contacts = new ArrayList<>();

    private DataRepository() {
        // Начальные данные как на скриншотах
        products.add(new Product("iPhone 15 Pro Max 256GB", "APL-IP15PM-256", "Смартфоны", 850000, 8));
        products.add(new Product("Samsung Galaxy S25 Ultra", "SAM-S25U-512", "Смартфоны", 680000, 3));
        products.add(new Product("MacBook Pro 14 M4 Pro", "APL-MBP14-M4P", "Ноутбуки", 1450000, 0));
        products.add(new Product("Sony WH-1000XM5", "SNY-WH1000XM5", "Наушники", 185000, 15));
        products.add(new Product("iPad Pro 13 M4 Wi-Fi 256GB", "APL-IPADPRO13-256", "Планшеты", 780000, 6));
        products.add(new Product("Xiaomi 14 Ultra", "XMI-14U-512", "Смартфоны", 420000, 2));

        contacts.add(new Contact("TechImport LLP", "Марат Ахметов", "Supplier", 24, 12500000));
        contacts.add(new Contact("Samsung KZ", "Сеитжан Ауезов", "Supplier", 15, 8900000));
        contacts.add(new Contact("TOO AlmaTech", "Дамир Ержанов", "Buyer", 18, 5600000));
        contacts.add(new Contact("ИП Алибек Жансейтов", "Алибек Жансейтов", "Buyer", 11, 2900000));

        operations.add(new Operation("ИП Алибек Жансейтов", "iPhone 15 Pro Max x2", "2026-02-23", "Sale", 1700000));
        operations.add(new Operation("TechImport LLP", "iPhone 15 Pro Max x5", "2026-02-22", "Purchase", 3600000));
    }

    public int getTotalStock() {
        int total = 0;
        for (Product p : products) total += p.quantity;
        return total;
    }

    public double getTotalValue() {
        double total = 0;
        for (Product p : products) total += p.price * p.quantity;
        return total;
    }

    public double getTotalIncome() {
        double total = 0;
        for (Operation o : operations) if (o.type.equals("Sale")) total += o.amount;
        return total;
    }

    public double getTotalExpenses() {
        double total = 0;
        for (Operation o : operations) if (o.type.equals("Purchase")) total += o.amount;
        return total;
    }
}