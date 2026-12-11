import factory.*;
import product.*;

import java.time.LocalDate;

public class Main {

    public static void clientCode(WaterFactory factory, String name,
                                  double volumeMl, double temperature) {
        factory.showInfo();
        Water water = factory.createWater(name, volumeMl, temperature);
        System.out.println("\nСоздан продукт: " + water.getInfo());
        System.out.println(water.drink());
        water.heat(30);
        System.out.println("После нагрева: " + water.getInfo() + "\n");
    }

    public static void main(String[] args) {
        System.out.println("FACTORY METHOD PATTERN — ВОДА");

        String today = LocalDate.now().toString();

        // 1. Фабрика минеральной воды
        WaterFactory mineralFactory = new MineralWaterFactory(
                "АкваМинерал",
                "Кавказские Минеральные Воды",
                today,
                "LIC-2026-001",
                "ISO 9001",
                5_000_000
        );
        clientCode(mineralFactory, "Нарзан", 500, 18.0);

        // 2. Фабрика родниковой воды
        WaterFactory springFactory = new SpringWaterFactory(
                "ЖивойРодник",
                "Алтайский край",
                today,
                "Серебряный ключ",
                "Заповедная",
                9.5
        );
        clientCode(springFactory, "Алтайская", 1500, 10.0);

        // 3. Фабрика дистиллированной воды
        WaterFactory distilledFactory = new DistilledWaterFactory(
                "ЧистаH2O",
                "Москва",
                today,
                "Дистиллятор D-500",
                true,
                "B-2026-1209"
        );
        clientCode(distilledFactory, "Лабораторная", 5000, 22.0);
    }
}