package Pharmacy;

import java.time.LocalDate;
import java.util.UUID;

public class Medicine {
    private final String id;
    private String name, category;
    private int stock, reorderLevel;
    private double unitPrice;
    private LocalDate expiryDate;

    public Medicine(String name, String category, int stock, int reorderLevel, double unitPrice, LocalDate expiryDate) {
        this(UUID.randomUUID().toString(), name, category, stock, reorderLevel, unitPrice, expiryDate);
    }
    public Medicine(String id, String name, String category, int stock, int reorderLevel, double unitPrice, LocalDate expiryDate) {
        if (id == null || id.isBlank() || name == null || name.isBlank()) throw new IllegalArgumentException("Medicine ID and name are required");
        if (stock < 0 || reorderLevel < 0 || unitPrice < 0) throw new IllegalArgumentException("Stock, reorder level, and price cannot be negative");
        this.id=id; this.name=name.trim(); this.category=category == null ? "Other" : category.trim();
        this.stock=stock; this.reorderLevel=reorderLevel; this.unitPrice=unitPrice; this.expiryDate=expiryDate;
    }
    public String getId(){return id;} public String getName(){return name;} public String getCategory(){return category;}
    public int getStock(){return stock;} public int getReorderLevel(){return reorderLevel;} public double getUnitPrice(){return unitPrice;}
    public LocalDate getExpiryDate(){return expiryDate;}
    public boolean isLowStock(){return stock <= reorderLevel;}
    public boolean isExpired(){return expiryDate != null && expiryDate.isBefore(LocalDate.now());}
    public boolean isExpiringSoon(){return expiryDate != null && !isExpired() && !expiryDate.isAfter(LocalDate.now().plusDays(30));}
    void addStock(int quantity){if(quantity<=0) throw new IllegalArgumentException("Quantity must be positive"); stock+=quantity;}
    void restoreStock(int value){stock=value;}
    void dispense(int quantity){if(quantity<=0) throw new IllegalArgumentException("Quantity must be positive"); if(isExpired()) throw new IllegalStateException("Expired medicine cannot be dispensed"); if(quantity>stock) throw new IllegalStateException("Not enough stock"); stock-=quantity;}
}
