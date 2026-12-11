package factory;

import product.Water;

public abstract class WaterFactory {
    private String factoryName;
    private String location;
    private String productionDate;

    public WaterFactory(String factoryName, String location, String productionDate) {
        this.factoryName = factoryName;
        this.location = location;
        this.productionDate = productionDate;
    }

    // Геттеры и сеттеры
    public String getFactoryName() { return factoryName; }
    public void setFactoryName(String factoryName) {
        if (factoryName == null || factoryName.trim().isEmpty())
            throw new IllegalArgumentException("Название фабрики не может быть пустым");
        this.factoryName = factoryName;
    }

    public String getLocation() { return location; }
    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty())
            throw new IllegalArgumentException("Локация не может быть пустой");
        this.location = location;
    }

    public String getProductionDate() { return productionDate; }
    public void setProductionDate(String productionDate) {
        if (productionDate == null || productionDate.trim().isEmpty())
            throw new IllegalArgumentException("Дата производства не может быть пустой");
        this.productionDate = productionDate;
    }

    // Собственные методы (≥ 3)
    public abstract Water createWater(String name, double volumeMl, double temperature);

    public String getFactoryInfo() {
        return String.format("Фабрика: %s, расположение: %s, дата производства: %s",
                factoryName, location, productionDate);
    }

    public void showInfo() {
        System.out.println("=".repeat(50));
        System.out.println("  Фабрика: " + factoryName);
        System.out.println("  Расположение: " + location);
        System.out.println("  Дата производства: " + productionDate);
        System.out.println("=".repeat(50));
    }
}
