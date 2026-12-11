package factory;

import product.MineralWater;
import product.Water;

public class MineralWaterFactory extends WaterFactory {
    private String licenseNumber;
    private String certification;
    private int annualOutput;

    public MineralWaterFactory(String factoryName, String location, String productionDate,
                               String licenseNumber, String certification, int annualOutput) {
        super(factoryName, location, productionDate);
        this.licenseNumber = licenseNumber;
        this.certification = certification;
        this.annualOutput = annualOutput;
    }

    // Геттеры и сеттеры
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.trim().isEmpty())
            throw new IllegalArgumentException("Номер лицензии не может быть пустым");
        this.licenseNumber = licenseNumber;
    }

    public String getCertification() { return certification; }
    public void setCertification(String certification) {
        if (certification == null || certification.trim().isEmpty())
            throw new IllegalArgumentException("Сертификат не может быть пустым");
        this.certification = certification;
    }

    public int getAnnualOutput() { return annualOutput; }
    public void setAnnualOutput(int annualOutput) {
        if (annualOutput < 0)
            throw new IllegalArgumentException("Годовой объём не может быть отрицательным");
        this.annualOutput = annualOutput;
    }

    // Фабричный метод
    @Override
    public Water createWater(String name, double volumeMl, double temperature) {
        return new MineralWater(name, volumeMl, temperature,
                2.5, 150.0, getFactoryName());
    }

    @Override
    public String getFactoryInfo() {
        return String.format("%s, лицензия: %s, сертификат: %s, годовой выпуск: %d л",
                super.getFactoryInfo(), licenseNumber, certification, annualOutput);
    }

    @Override
    public void showInfo() {
        super.showInfo();
        System.out.println("  Лицензия: " + licenseNumber);
        System.out.println("  Сертификат: " + certification);
        System.out.println("  Годовой выпуск: " + annualOutput + " л");
        System.out.println("=".repeat(50));
    }
}