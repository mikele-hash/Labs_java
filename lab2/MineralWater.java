package product;

public class MineralWater extends Water {
    private double mineralization;   // г/л
    private double sourceDepth;      // метров
    private String brand;

    public MineralWater(String name, double volumeMl, double temperature,
                        double mineralization, double sourceDepth, String brand) {
        super(name, volumeMl, temperature);
        this.mineralization = mineralization;
        this.sourceDepth = sourceDepth;
        this.brand = brand;
    }

    // Геттеры и сеттеры
    public double getMineralization() { return mineralization; }
    public void setMineralization(double mineralization) {
        if (mineralization < 0) throw new IllegalArgumentException("Минерализация не может быть отрицательной");
        this.mineralization = mineralization;
    }

    public double getSourceDepth() { return sourceDepth; }
    public void setSourceDepth(double sourceDepth) {
        if (sourceDepth < 0) throw new IllegalArgumentException("Глубина не может быть отрицательной");
        this.sourceDepth = sourceDepth;
    }

    public String getBrand() { return brand; }
    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty())
            throw new IllegalArgumentException("Бренд не может быть пустым");
        this.brand = brand;
    }

    // Собственные методы
    @Override
    public String getInfo() {
        return String.format("Минеральная вода '%s' (%s), объём: %.0f мл, t°: %.1f°C, " +
                "минерализация: %.1f г/л, глубина источника: %.1f м",
                getName(), brand, getVolumeMl(), getTemperature(), mineralization, sourceDepth);
    }

    @Override
    public String drink() {
        return "Вы пьёте минеральную воду '" + getName() + "' — полезно для здоровья!";
    }

    @Override
    public void heat(double degrees) {
        setTemperature(getTemperature() + degrees);
        System.out.printf("Минеральная вода '%s' нагрета на %.1f°C. Новая температура: %.1f°C%n",
                getName(), degrees, getTemperature());
    }
}