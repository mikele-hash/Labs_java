package product;

public class SpringWater extends Water {
    private double phLevel;
    private String region;
    private String purityClass;

    public SpringWater(String name, double volumeMl, double temperature,
                       double phLevel, String region, String purityClass) {
        super(name, volumeMl, temperature);
        this.phLevel = phLevel;
        this.region = region;
        this.purityClass = purityClass;
    }

    // Геттеры и сеттеры
    public double getPhLevel() { return phLevel; }
    public void setPhLevel(double phLevel) {
        if (phLevel < 0 || phLevel > 14)
            throw new IllegalArgumentException("pH должен быть в диапазоне 0–14");
        this.phLevel = phLevel;
    }

    public String getRegion() { return region; }
    public void setRegion(String region) {
        if (region == null || region.trim().isEmpty())
            throw new IllegalArgumentException("Регион не может быть пустым");
        this.region = region;
    }

    public String getPurityClass() { return purityClass; }
    public void setPurityClass(String purityClass) {
        if (purityClass == null || purityClass.trim().isEmpty())
            throw new IllegalArgumentException("Класс чистоты не может быть пустым");
        this.purityClass = purityClass;
    }

    // Собственные методы
    @Override
    public String getInfo() {
        return String.format("Родниковая вода '%s', регион: %s, pH: %.1f, класс чистоты: %s, " +
                "объём: %.0f мл, t°: %.1f°C",
                getName(), region, phLevel, purityClass, getVolumeMl(), getTemperature());
    }

    @Override
    public String drink() {
        return "Вы пьёте чистую родниковую воду '" + getName() + "' из региона " + region + "!";
    }

    @Override
    public void heat(double degrees) {
        setTemperature(getTemperature() + degrees);
        System.out.printf("Родниковая вода '%s' нагрета на %.1f°C. Новая температура: %.1f°C%n",
                getName(), degrees, getTemperature());
    }
}