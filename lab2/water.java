package product;

public abstract class Water {
    private String name;
    private double volumeMl;
    private double temperature;

    public Water(String name, double volumeMl, double temperature) {
        this.name = name;
        this.volumeMl = volumeMl;
        this.temperature = temperature;
    }

    // --- Геттеры и сеттеры ---
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Название не может быть пустым");
        this.name = name;
    }

    public double getVolumeMl() { return volumeMl; }
    public void setVolumeMl(double volumeMl) {
        if (volumeMl <= 0)
            throw new IllegalArgumentException("Объём должен быть положительным");
        this.volumeMl = volumeMl;
    }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) {
        if (temperature < -273.15)
            throw new IllegalArgumentException("Температура ниже абсолютного нуля");
        this.temperature = temperature;
    }

    // --- Собственные методы (≥ 3) ---
    public abstract String getInfo();
    public abstract String drink();
    public abstract void heat(double degrees);
}