package service;

import exception.ProductNotFoundException;
import model.Product;
import util.FileHandler;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class InventoryService {

    private List<Product> products;
    private FileHandler fileHandler;

    public InventoryService() {
        this.fileHandler = new FileHandler();
        this.products = new ArrayList<>();

        loadInventory();
    }

    private void loadInventory() {
        System.out.println("=== Loading Inventory ===");
        this.products = fileHandler.loadProducts();

        if (products.isEmpty()) {
            System.out.println("No products found.");
        } else {
            System.out.println("Successfully loaded " + products.size() + " products.");
        }
        System.out.println("========================");
    }

    public Product addProduct(String name, String category, double price, int stock) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty!");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be empty!");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0!");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }

        name = name.trim();
        category = category.trim();

        Product newProduct = new Product(name, category, price, stock);

        products.add(newProduct);

        fileHandler.saveProducts(products);

        System.out.println("\nProduct added successfully!");
        System.out.println("  Product ID: " + newProduct.getId());
        System.out.println("  Name: " + newProduct.getName());
        System.out.println("  Category: " + newProduct.getCategory());
        System.out.println("  Price: " + newProduct.getPrice());
        System.out.println("  Stock: " + newProduct.getStock());

        return newProduct;
    }

    public void viewAllProducts() {
        System.out.println("PRODUCT INVENTORY");

        if (products.isEmpty()) {
            System.out.println("No products available in inventory.");
            return;
        }

        System.out.println("ID       Product Name      Category     Price          Stock");


        for (Product product : products) {
            System.out.println(product.getId() + "       " +
                            product.getName() + "       " +
                            product.getCategory() + "       " +
                            product.getPrice() + "       " +
                            product.getStock());
        }

        System.out.println("Total Products: " + products.size());
    }

    public Product findProductById(int productId) {
        for (Product product : products) {
            if (product.getId() == productId) {
                return product;
            }
        }
        return null;
    }

    public void updateProduct(int productId, Scanner scanner) {
        Product product = findProductById(productId);

        if (product == null) {
            throw new ProductNotFoundException("Product with ID " + productId + " not found!");
        }

        System.out.println("=== Current Product Details ===");
        System.out.println("ID: " + product.getId());
        System.out.println("Name: " + product.getName());
        System.out.println("Category: " + product.getCategory());
        System.out.println("Price: " + product.getPrice());
        System.out.println("Stock: " + product.getStock());
        System.out.println("==============================");

        System.out.println("What would you like to update?");
        System.out.println("1. Update Price");
        System.out.println("2. Update Stock");
        System.out.println("3. Update Both");
        System.out.println("4. Cancel");
        System.out.println("Enter your choice: ");

        int choice;
        try {
            choice = scanner.nextInt();
            scanner.nextLine();
        } catch (Exception e) {
            scanner.nextLine();
            throw new InputMismatchException("Invalid input!");
        }

        boolean updated = false;

        switch (choice) {
            case 1:
                System.out.println("Enter new price: ");
                try {
                    double newPrice = scanner.nextDouble();
                    scanner.nextLine();

                    if (newPrice <= 0) {
                        throw new InputMismatchException("Price must be greater than 0!");
                    }

                    double oldPrice = product.getPrice();
                    product.setPrice(newPrice);
                    updated = true;

                    System.out.println("Price updated successfully!");
                    System.out.println("  Old Price: " + oldPrice);
                    System.out.println("  New Price: " + newPrice);
                } catch (Exception e) {
                    scanner.nextLine();
                    throw new InputMismatchException("Invalid price format!");
                }
                break;

            case 2:
                System.out.println("Enter new Stock: ");
                try {
                    int newStock = scanner.nextInt();
                    scanner.nextLine();

                    if (newStock < 0) {
                        throw new InputMismatchException("Stock cannot be negative!");
                    }

                    int oldStock = product.getStock();
                    product.setStock(newStock);
                    updated = true;

                    System.out.println("Stock updated successfully!");
                    System.out.println("  Old Stock: " + oldStock);
                    System.out.println("  New Stock: " + newStock);
                } catch (Exception e) {
                    scanner.nextLine();
                    throw new InputMismatchException("Invalid stock format!");
                }
                break;

            case 3:
                System.out.println("Enter new price: ");
                double newPrice;
                try {
                    newPrice = scanner.nextDouble();
                    scanner.nextLine();
                    if (newPrice <= 0) {
                        throw new InputMismatchException("Price must be greater than 0!");
                    }
                } catch (Exception e) {
                    scanner.nextLine();
                    throw new InputMismatchException("Invalid price formate!");
                }

                System.out.println("Enter new Stock: ");
                int newStock;
                try {
                    newStock = scanner.nextInt();
                    scanner.nextLine();

                    if (newStock < 0) {
                        throw new InputMismatchException("Stock cannot be negative!");
                    }
                } catch (Exception e) {
                    scanner.nextLine();
                    throw new InputMismatchException("Invalid stock format!");
                }

                double oldPrice = product.getPrice();
                int oldStock = product.getStock();

                product.setPrice(newPrice);
                product.setStock(newStock);
                updated = true;

                System.out.println("Product updated successfully!");
                System.out.println("  Price: " + oldPrice + " -> " + newPrice);
                System.out.println("  Stock: " + oldStock + " -> " + newStock);
                break;

            case 4:
                System.out.println("Update cancelled.");
                return;

            default:
                System.out.println("Invalid choice!");
                return;
        }

        if (updated) {
            fileHandler.saveProducts(products);
            System.out.println("Changes saved to file.\n");
        }

    }

    public void deleteProduct(int productId, Scanner scanner) {

        Product product = findProductById(productId);

        if (product == null) {
            throw new ProductNotFoundException("Product with ID " + productId + " not found!");
        }

        System.out.println("=== Product to Delete ===");
        System.out.println("ID: " + product.getId());
        System.out.println("Name: " + product.getName());
        System.out.println("Category: " + product.getCategory());
        System.out.println("Price: " + product.getPrice());
        System.out.println("Stock: " + product.getStock());
        System.out.println("========================");

        System.out.println("Are you sure you want to delete this product? (Y/N): ");
        String confirmation = scanner.nextLine().trim().toUpperCase();

        if (confirmation.equals("Y") || confirmation.equals("YES")) {

            products.remove(product);

            fileHandler.saveProducts(products);

            System.out.println("Product deleted successfully!");
            System.out.println("  Deleted: " + product.getName() + " (ID: " + productId + ")");

        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    public List<Product> getProducts() {
        return products;
    }

    public FileHandler getFileHandler() {
        return fileHandler;
    }

    public int getProductCount() {
        return products.size();
    }

}
