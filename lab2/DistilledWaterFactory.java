package factory;

import product.DistilledWater;
import product.Water;

public class DistilledWaterFactory extends WaterFactory {
    private String equipmentType;
    private boolean labControl;
    private String batchNumber;

    public DistilledWaterFactory(String factoryName, String location, String productionDate,
                                 String equipmentType, boolean labControl, String batchNumber) {
        super(factoryName, location, productionDate);
        this.equipmentType = equipmentType;
        this.labControl = labControl;
        this.batchNumber = batchNumber;
    }

    // Геттеры и сеттеры
    public String getEquipmentType() { return equipmentType; }
    public void setEquipmentType(String equipmentType) {
        if (equipmentType == null || equipmentType.trim().isEmpty())
            throw new IllegalArgumentException("Тип оборудования не может быть пустым");
        this.equipmentType = equipmentType;
    }

    public boolean isLabControl() { return labControl; }
    public void setLabControl(boolean labControl) { this.labControl = labControl; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) {
        if (batchNumber == null || batchNumber.trim().isEmpty())
            throw new IllegalArgumentException("Номер партии не может быть пустым");
        this.batchNumber = batchNumber;
    }

    // Фабричный метод
    @Override
    public Water createWater(String name, double volumeMl, double temperature) {
        return new DistilledWater(name, volumeMl, temperature,
                equipmentType, 99.9, "Пластиковая канистра");
    }

    @Override
    public String getFactoryInfo() {
        String labStr = labControl ? "Да" : "Нет";
        return String.format("%s, оборудование: %s, лаб. контроль: %s, партия: %s",
                super.getFactoryInfo(), equipmentType, labStr, batchNumber);
    }

    @Override
    public void showInfo() {
        super.showInfo();
        System.out.println("  Оборудование: " + equipmentType);
        System.out.println("  Лабораторный контроль: " + (labControl ? "Да" : "Нет"));
        System.out.println("  Номер партии: " + batchNumber);
        System.out.println("=".repeat(50));
    }
}