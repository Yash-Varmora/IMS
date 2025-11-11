package util;

import model.Product;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private static final String PRODUCTS_FILE = "data/products.txt";
    private static final String SALES_FILE = "data/sales.txt";

    public List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();

        File file = new File(PRODUCTS_FILE);

        if (!file.exists()) {
            System.out.println("No existing product file found.");
            return products;
        }

        int maxId = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    String[] parts = line.split("\\|");

                    if (parts.length != 5) {
                        System.out.println("Warning: Invalid format at line " + lineNumber + " - skipping");
                        continue;
                    }

                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    String category = parts[2].trim();
                    double price = Double.parseDouble(parts[3].trim());
                    int stock = Integer.parseInt(parts[4].trim());

                    Product product = new Product(id, name, category, price, stock);

                    products.add(product);

                    if (id > maxId) {
                        maxId = id;
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Warning: Invalid number format at line " + lineNumber + " - skipping");
                    System.out.println("Line content: " + line);
                }
            }

            Product.setIdCounter(maxId);
            System.out.println("Successfully loaded " + products.size() + " products from file.");

        } catch (IOException e) {
            System.out.println("Error reading products file: " + e.getMessage());
        }

        return products;
    }

    public void saveProducts(List<Product> products){
        File directory = new File("data");

        if (!directory.exists()) {
            if (directory.mkdirs()) {
                System.out.println("Created data directory.");
            } else {
                System.out.println("Failed to create data directory!");
                return;
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PRODUCTS_FILE))) {

            for(Product product : products){

                String line = product.getId() + "|" + product.getName() + "|" + product.getCategory() + "|" + product.getPrice() + "|" + product.getStock();

                writer.write(line);
                writer.newLine();
            }

            System.out.println("Products saved successfully to file.");
        } catch (IOException e) {
            System.out.println("Error saving products to file: " + e.getMessage());
        }
    }

    public void saveSale(String saleDetails){
        File directory = new File("data");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SALES_FILE, true))) {

            writer.write(saleDetails);
            writer.newLine();

            System.out.println("Sale recorded successfully.");

        } catch (IOException e) {
            System.out.println("Error saving sale to file: " + e.getMessage());
        }
    }
}
