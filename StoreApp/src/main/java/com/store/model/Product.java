package com.store.model;

public class Product {
    private int id;
    private String name;
    private String description;
    private int categoryId;
    private String categoryName;
    private int manufacturerId;
    private String manufacturerName;
    private int supplierId;
    private String supplierName;
    private int unitId;
    private String unitName;
    private double price;
    private int stockQty;
    private int discount;
    private String imagePath;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int v) { this.categoryId = v; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String v) { this.categoryName = v; }
    public int getManufacturerId() { return manufacturerId; }
    public void setManufacturerId(int v) { this.manufacturerId = v; }
    public String getManufacturerName() { return manufacturerName; }
    public void setManufacturerName(String v) { this.manufacturerName = v; }
    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int v) { this.supplierId = v; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String v) { this.supplierName = v; }
    public int getUnitId() { return unitId; }
    public void setUnitId(int v) { this.unitId = v; }
    public String getUnitName() { return unitName; }
    public void setUnitName(String v) { this.unitName = v; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }
    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public double getFinalPrice() {
        return price * (100 - discount) / 100.0;
    }
}
