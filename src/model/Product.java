package model;

public class Product {

    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;

    // last product id
    private static int idCounter = 0;

    public Product(String name, String category, double price, int stock) {
        this.id = ++idCounter;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public Product(int id, String name, String category, double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public static int getIdCounter() {
        return idCounter;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public static void setIdCounter(int idCounter) {
        Product.idCounter = idCounter;
    }



    @Override
    public String toString() {
        return " Product Details:\n"
                + " Product ID        : " + id + "\n"
                + " Product Name      : " + name + "\n"
                + " Category          : " + category + "\n"
                + " Price             : " + String.format("%.2f", price) + "\n"
                + " Stock             : " + stock + "\n";
    }
}
