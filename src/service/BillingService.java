package service;

import exception.InsufficientStockException;
import model.Product;
import util.FileHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BillingService {

    private InventoryService inventoryService;  // Reference to inventory for product access
    private FileHandler fileHandler;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public BillingService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
        this.fileHandler = inventoryService.getFileHandler();

    }

    private class CartItem {
        private Product product;
        private int quantityPurchased;

        public CartItem(Product product, int quantityPurchased) {
            this.product = product;
            this.quantityPurchased = quantityPurchased;
        }

        public double getItemTotal() {
            return product.getPrice() * quantityPurchased;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantityPurchased() {
            return quantityPurchased;
        }
    }

    public void generateBill(Scanner scanner) throws InsufficientStockException {
        if (inventoryService.getProductCount() == 0) {
            System.out.println("Cannot generate bill. No products in inventory!");
            return;
        }

        List<CartItem> cart = new ArrayList<>();

        System.out.println("BILLING");

        inventoryService.viewAllProducts();

        boolean shopping = true;

        while (shopping) {
            try {
                System.out.println("Enter Product ID to purchase (0 to finish): ");
                int productId = scanner.nextInt();
                scanner.nextLine();

                if (productId == 0) {
                    if (cart.isEmpty()) {
                        System.out.println("No items in cart.");
                        return;
                    }
                    break;
                }

                Product product = inventoryService.findProductById(productId);

                if (product == null) {
                    System.out.println("Product not found!");
                    continue;
                }

                System.out.println("Selected: " + product.getName() +
                        " | Price: " + product.getPrice() +
                        " | Available: " + product.getStock());

                System.out.println("Enter stock: ");
                int stock = scanner.nextInt();
                scanner.nextLine();

                if (stock <= 0) {
                    System.out.println("stock must be greater than 0!");
                    continue;
                }

                if (stock > product.getStock()) {
                    throw new InsufficientStockException(
                            "Insufficient stock for " + product.getName() +
                                    "! Only " + product.getStock() + " units available."
                    );
                }

                CartItem cartItem = new CartItem(product, stock);
                cart.add(cartItem);
                System.out.println("Added to cart: " + stock + " x " + product.getName());

                System.out.println("\nAdd more items? (Y/N): ");
                String choice = scanner.nextLine().trim().toUpperCase();

                if (choice.equals("N")) {
                    shopping = false;
                }

            } catch (InsufficientStockException e) {
                System.out.println(e.getMessage());
                System.out.println("Continue shopping? (Y/N): ");
                String choice = scanner.nextLine().trim().toUpperCase();

                if (choice.equals("N")) {
                    if (cart.isEmpty()) {
                        return;
                    }
                    shopping = false;
                }
            } catch (Exception e) {
                scanner.nextLine();
                System.out.println("Invalid input!");
            }
        }

        if (cart.isEmpty()) {
            System.out.println("No items in cart.");
            return;
        }

        // Display bill
        displayBill(cart);

        // Process transaction
        processTransaction(cart);
    }

    private void displayBill(List<CartItem> cart) {

        LocalDateTime now = LocalDateTime.now();

        double grandTotal = 0.0;
        for (CartItem item : cart) {
            grandTotal += item.getItemTotal();
        }

        System.out.println("BILL");
        System.out.println("Date: " + now.format(DATE_FORMATTER) + " | Time: " + now.format(TIME_FORMATTER));

        System.out.printf("Item     Name       Qty         Price        Total");

        for (CartItem item : cart) {
            Product product = item.getProduct();
            System.out.printf(product.getName() + "      " + item.getQuantityPurchased() + "      " + product.getPrice() + "      " + item.getItemTotal());
        }

        System.out.printf("Grand Total: " + String.format("%.2f", grandTotal));
    }

    private void processTransaction(List<CartItem> cart) {

        LocalDateTime now = LocalDateTime.now();
        String date = now.format(DATE_FORMATTER);
        String time = now.format(TIME_FORMATTER);

        double grandTotal = 0.0;
        for (CartItem item : cart) {
            grandTotal += item.getItemTotal();
        }

        for (CartItem item : cart) {
            Product product = item.getProduct();
            int newStock = product.getStock() - item.getQuantityPurchased();
            product.setStock(newStock);
        }

        fileHandler.saveProducts(inventoryService.getProducts());

        StringBuilder itemsBuilder = new StringBuilder();
        for (int i = 0; i < cart.size(); i++) {
            CartItem item = cart.get(i);
            itemsBuilder.append(item.getProduct().getName())
                    .append("(")
                    .append(item.getQuantityPurchased())
                    .append(")");

            if (i < cart.size() - 1) {
                itemsBuilder.append(", ");
            }
        }

        String saleRecord = date + "|" + time + "|" +
                String.format("%.2f", grandTotal) + "|" +
                itemsBuilder;

        fileHandler.saveSale(saleRecord);

        System.out.println("Transaction completed successfully!");
        System.out.println("Total: " + String.format("%.2f", grandTotal));
    }
}
