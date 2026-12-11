package factory;

import product.SpringWater;
import product.Water;

public class SpringWaterFactory extends WaterFactory {
    private String springName;
    private String ecologicalZone;
    private double qualityRating;

    public SpringWaterFactory(String factoryName, String location, String productionDate,
                              String springName, String ecologicalZone, double qualityRating) {
        super(factoryName, location, productionDate);
        this.springName = springName;
        this.ecologicalZone = ecologicalZone;
        this.qualityRating = qualityRating;
    }

    // Геттеры и сеттеры
    public String getSpringName() { return springName; }
    public void setSpringName(String springName) {
        if (springName == null || springName.trim().isEmpty())
            throw new IllegalArgumentException("Название родника не может быть пустым");
        this.springName = springName;
    }

    public String getEcologicalZone() { return ecologicalZone; }
    public void setEcologicalZone(String ecologicalZone) {
        if (ecologicalZone == null || ecologicalZone.trim().isEmpty())
            throw new IllegalArgumentException("Экологическая зона не может быть пустой");
        this.ecologicalZone = ecologicalZone;
    }

    public double getQualityRating() { return qualityRating; }
    public void setQualityRating(double qualityRating) {
        if (qualityRating < 0 || qualityRating > 10)
            throw new IllegalArgumentException("Рейтинг качества должен быть в диапазоне 0–10");
        this.qualityRating = qualityRating;
    }

    // Фабричный метод
    @Override
    public Water createWater(String name, double volumeMl, double temperature) {
        return new SpringWater(name, volumeMl, temperature,
                7.2, getLocation(), "Высшая");
    }

    @Override
    public String getFactoryInfo() {
        return String.format("%s, родник: %s, экозона: %s, рейтинг качества: %.1f/10",
                super.getFactoryInfo(), springName, ecologicalZone, qualityRating);
    }

    @Override
    public void showInfo() {
        super.showInfo();
        System.out.println("  Родник: " + springName);
        System.out.println("  Экологическая зона: " + ecologicalZone);
        System.out.println("  Рейтинг качества: " + qualityRating + "/10");
        System.out.println("=".repeat(50));
    }
}