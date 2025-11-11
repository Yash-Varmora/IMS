import exception.InsufficientStockException;
import service.BillingService;
import service.InventoryService;

import java.util.InputMismatchException;
import java.util.Scanner;

public class InventoryMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("INVENTORY MANAGEMENT / SHOP BILLING SYSTEM");

        InventoryService inventoryService = new InventoryService();
        BillingService billingService = new BillingService(inventoryService);

        boolean running = true;

        while (running) {
            try {
                displayMenu();

                System.out.println("Enter your choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();

                System.out.println();

                switch (choice) {
                    case 1:
                        handleAddProduct(scanner, inventoryService);
                        break;

                    case 2:
                        inventoryService.viewAllProducts();
                        break;

                    case 3:
                        handleUpdateProduct(scanner, inventoryService);
                        break;

                    case 4:
                        handleDeleteProduct(scanner, inventoryService);
                        break;

                    case 5:
                        handleGenerateBill(scanner, billingService);
                        break;

                    case 6:
                        running = false;
                        System.out.println("\nExiting system. Thank you!");
                        break;

                    default:
                        System.out.println("Invalid choice! Please select 1-6.");
                }

                if (running && choice != 2) {
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                }

            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Invalid input! Please enter a number.");
                System.out.println("Press Enter to continue...");
                scanner.nextLine();

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                System.out.println("Press Enter to continue...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n============ MAIN MENU ============");
        System.out.println("1. Add Product");
        System.out.println("2. View All Products");
        System.out.println("3. Update Product");
        System.out.println("4. Delete Product");
        System.out.println("5. Purchase / Generate Bill");
        System.out.println("6. Exit");
        System.out.println("===================================");
    }

    private static void handleAddProduct(Scanner scanner, InventoryService inventoryService) {
        System.out.println("=== ADD PRODUCT ===");

        System.out.println("Enter product name: ");
        String name = scanner.nextLine().trim();

        System.out.println("Enter category: ");
        String category = scanner.nextLine().trim();

        System.out.println("Enter price: ");
        double price = scanner.nextDouble();

        System.out.println("Enter stock: ");
        int stock = scanner.nextInt();
        scanner.nextLine();

        inventoryService.addProduct(name, category, price, stock);
    }

    private static void handleUpdateProduct(Scanner scanner, InventoryService inventoryService) {
        System.out.println("=== UPDATE PRODUCT ===");

        inventoryService.viewAllProducts();

        if (inventoryService.getProductCount() == 0) {
            return;
        }

        System.out.println("Enter Product ID to update: ");
        int productId = scanner.nextInt();
        scanner.nextLine();

        inventoryService.updateProduct(productId, scanner);
    }

    private static void handleDeleteProduct(Scanner scanner, InventoryService inventoryService) {
        System.out.println("=== DELETE PRODUCT ===");

        inventoryService.viewAllProducts();

        if (inventoryService.getProductCount() == 0) {
            return;
        }

        System.out.println("Enter Product ID to delete: ");
        int productId = scanner.nextInt();
        scanner.nextLine();

        inventoryService.deleteProduct(productId, scanner);
    }

    private static void handleGenerateBill(Scanner scanner, BillingService billingService) {
        try {
            billingService.generateBill(scanner);
        } catch (InsufficientStockException e) {
            System.out.println(e.getMessage());
        }
    }
}
