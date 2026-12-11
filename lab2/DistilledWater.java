package product;

public class DistilledWater extends Water {
    private String distillationMethod;
    private double purityPercent;
    private String containerType;

    public DistilledWater(String name, double volumeMl, double temperature,
                          String distillationMethod, double purityPercent, String containerType) {
        super(name, volumeMl, temperature);
        this.distillationMethod = distillationMethod;
        this.purityPercent = purityPercent;
        this.containerType = containerType;
    }

    // Геттеры и сеттеры
    public String getDistillationMethod() { return distillationMethod; }
    public void setDistillationMethod(String distillationMethod) {
        if (distillationMethod == null || distillationMethod.trim().isEmpty())
            throw new IllegalArgumentException("Метод дистилляции не может быть пустым");
        this.distillationMethod = distillationMethod;
    }

    public double getPurityPercent() { return purityPercent; }
    public void setPurityPercent(double purityPercent) {
        if (purityPercent < 0 || purityPercent > 100)
            throw new IllegalArgumentException("Чистота должна быть в диапазоне 0–100%");
        this.purityPercent = purityPercent;
    }

    public String getContainerType() { return containerType; }
    public void setContainerType(String containerType) {
        if (containerType == null || containerType.trim().isEmpty())
            throw new IllegalArgumentException("Тип контейнера не может быть пустым");
        this.containerType = containerType;
    }

    // Собственные методы
    @Override
    public String getInfo() {
        return String.format("Дистиллированная вода '%s', метод: %s, чистота: %.2f%%, " +
                "контейнер: %s, объём: %.0f мл, t°: %.1f°C",
                getName(), distillationMethod, purityPercent, containerType,
                getVolumeMl(), getTemperature());
    }

    @Override
    public String drink() {
        return String.format("Вы пьёте дистиллированную воду '%s' (чистота %.2f%%). " +
                "Не рекомендуется для постоянного употребления!", getName(), purityPercent);
    }

    @Override
    public void heat(double degrees) {
        setTemperature(getTemperature() + degrees);
        System.out.printf("Дистиллированная вода '%s' нагрета на %.1f°C. Новая температура: %.1f°C%n",
                getName(), degrees, getTemperature());
    }
}