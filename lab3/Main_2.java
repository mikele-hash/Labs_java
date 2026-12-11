import java.util.*;
abstract class Worker {
    private static final int HOURLY_RATE = 300;

    private String name;
    private double shiftHours;
    private boolean onShift;
    private double earned;
    private boolean busy;

    public Worker(String name) {
        this.name = name;
        this.onShift = false;
        this.busy = false;
        this.earned = 0.0;
    }

    public String getName() { return name; }
    public double getShiftHours() { return shiftHours; }
    public void setShiftHours(double hours) {
        if (hours <= 0 || hours > 24) throw new IllegalArgumentException("Смена: 0 < hours <= 24");
        this.shiftHours = hours;
    }
    public boolean isOnShift() { return onShift; }
    public boolean isBusy() { return busy; }
    public void setBusy(boolean busy) { this.busy = busy; }
    public double getEarned() { return earned; }
    protected void setEarned(double earned) { this.earned = earned; }

    public void startShift(double hours) {
        setShiftHours(hours);
        onShift = true;
        busy = false;
        System.out.printf("[%s] Начал смену на %.1f ч.%n", name, hours);
    }

    public double endShift() {
        if (!onShift) return 0.0;
        double salary = shiftHours * HOURLY_RATE;
        earned += salary;
        onShift = false;
        busy = false;
        System.out.printf("[%s] Смена окончена. Заработано: %.0f руб. (всего: %.0f руб.)%n",
                name, salary, earned);
        return salary;
    }

    public boolean isAvailable() { return onShift && !busy; }
    public abstract String doWork();
}

class Picker extends Worker {
    private static final int PICK_TIME_PER_ITEM = 45;

    public Picker(String name) { super(name); }

    @Override
    public String doWork() { return "[" + getName() + "] Сборщик готов."; }

    public double pickOrder(Order order) {
        setBusy(true);
        int itemsCount = order.getItems().size();
        double pickTime = itemsCount * PICK_TIME_PER_ITEM;
        System.out.printf("[%s] Собираю заказ #%d (%d поз. × %dс = %.0fс)%n",
                getName(), order.getOrderId(), itemsCount, PICK_TIME_PER_ITEM, pickTime);
        setBusy(false);
        return pickTime;
    }
}

class Courier extends Worker {
    private static final int SPEED = 30;
    private static final int EXIT_TIME = 60;
    private static final int HANDOVER_TIME = 60;

    private double penalty;
    private boolean noShow; // флаг неявки

    public Courier(String name) {
        super(name);
        this.penalty = 0.0;
        this.noShow = false;
    }

    public double getPenalty() { return penalty; }
    public boolean isNoShow() { return noShow; }
    public void resetNoShow() { this.noShow = false; }

    @Override
    public String doWork() { return "[" + getName() + "] Курьер готов."; }

    public double calculateDeliveryTime(double[] warehouseCoords, double[] userCoords) {
        double dx = warehouseCoords[0] - userCoords[0];
        double dy = warehouseCoords[1] - userCoords[1];
        double distance = Math.sqrt(dx * dx + dy * dy);
        return EXIT_TIME + distance * SPEED + HANDOVER_TIME;
    }

    public double deliverOrder(Order order, double[] warehouseCoords, double[] userCoords) {
        setBusy(true);
        double deliveryTime = calculateDeliveryTime(warehouseCoords, userCoords);
        System.out.printf("[%s] Доставляю заказ #%d. Время: %.0fс (%.1f мин)%n",
                getName(), order.getOrderId(), deliveryTime, deliveryTime / 60);
        setBusy(false);
        return deliveryTime;
    }

    public double returnToWarehouse(double deliveryTime) {
        System.out.printf("[%s] Возвращаюсь на склад. Время: %.0fс%n", getName(), deliveryTime);
        return deliveryTime;
    }

    public void applyPenalty(double amount) {
        penalty += amount;
        setEarned(Math.max(0, getEarned() - amount));
        System.out.printf("[%s] ШТРАФ: %.0f руб. (баланс: %.0f руб.)%n",
                getName(), amount, getEarned());
    }

    public void markNoShow() {
        this.noShow = true;
        System.out.printf("[%s] ⚠ НЕ ЯВИЛСЯ на смену!%n", getName());
    }
}

//  ТОВАР
class Product {
    private int productId;
    private String name;
    private double price;

    public Product(int productId, String name, double price) {
        this.productId = productId;
        this.name = name;
        setPrice(price);
    }

    public int getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Цена >= 0");
        this.price = price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        return productId == ((Product) o).productId;
    }

    @Override
    public int hashCode() { return Objects.hash(productId); }

    @Override
    public String toString() {
        return String.format("Product(%d, '%s', %.0fр)", productId, name, price);
    }
}

//  ПОЛЬЗОВАТЕЛЬ
class User {
    private int userId;
    private String name;
    private double x;
    private double y;
    private final List<Order> orders = new ArrayList<>();

    public User(int userId, String name, double x, double y) {
        this.userId = userId;
        this.name = name;
        setCoords(x, y);
    }

    public int getUserId() { return userId; }
    public String getName() { return name; }
    public double[] getCoords() { return new double[]{x, y}; }

    public void setCoords(double x, double y) {
        if (x < 1 || x > 100 || y < 1 || y > 100)
            throw new IllegalArgumentException("Координаты: 1..100");
        this.x = x;
        this.y = y;
    }

    public List<Order> getOrders() { return Collections.unmodifiableList(orders); }
    public void addOrder(Order order) { orders.add(order); }

    @Override
    public String toString() {
        return String.format("User(%d, '%s', coords=(%.0f,%.0f))", userId, name, x, y);
    }
}

//  ЗАКАЗ
class Order {
    private static int nextId = 1;

    private int orderId;
    private User user;
    private Map<Product, Integer> items;
    private String status;
    private Picker picker;
    private Courier courier;
    private double totalPrice;
    private Warehouse assignedWarehouse; // к какому складу назначен

    public Order(User user, Map<Product, Integer> items) {
        this.orderId = nextId++;
        this.user = user;
        this.items = new HashMap<>(items);
        this.status = "created";
        recalcTotal();
    }

    private void recalcTotal() {
        totalPrice = 0;
        for (Map.Entry<Product, Integer> e : items.entrySet()) {
            totalPrice += e.getKey().getPrice() * e.getValue();
        }
    }

    public int getOrderId() { return orderId; }
    public User getUser() { return user; }
    public Map<Product, Integer> getItems() { return Collections.unmodifiableMap(items); }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Picker getPicker() { return picker; }
    public void setPicker(Picker picker) { this.picker = picker; }
    public Courier getCourier() { return courier; }
    public void setCourier(Courier courier) { this.courier = courier; }
    public double getTotalPrice() { return totalPrice; }
    public Warehouse getAssignedWarehouse() { return assignedWarehouse; }
    public void setAssignedWarehouse(Warehouse w) { this.assignedWarehouse = w; }

    public void removeItem(Product product) {
        if (items.containsKey(product)) {
            totalPrice -= product.getPrice() * items.get(product);
            items.remove(product);
        }
    }

    public void cancel() {
        status = "cancelled";
        System.out.printf("Заказ #%d отменён пользователем %s%n", orderId, user.getName());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Order#%d(%s, [", orderId, user.getName()));
        boolean first = true;
        for (Map.Entry<Product, Integer> e : items.entrySet()) {
            if (!first) sb.append(", ");
            sb.append(e.getKey().getName()).append("×").append(e.getValue());
            first = false;
        }
        sb.append(String.format("], %.0fр, %s)", totalPrice, status));
        return sb.toString();
    }
}

//  ПОСТАВЩИК
class Supplier {
    private int supplierId;
    private String name;
    private Map<Product, Integer> catalog;
    private double reliability;

    public Supplier(int supplierId, String name, Map<Product, Integer> catalog, double reliability) {
        this.supplierId = supplierId;
        this.name = name;
        this.catalog = new HashMap<>(catalog);
        this.reliability = reliability;
    }

    public String getName() { return name; }
    public Map<Product, Integer> getCatalog() { return Collections.unmodifiableMap(catalog); }

    public Map<Product, Integer> deliver(Map<Product, Integer> requested) {
        Map<Product, Integer> delivered = new HashMap<>();
        for (Map.Entry<Product, Integer> entry : requested.entrySet()) {
            Product product = entry.getKey();
            int qty = entry.getValue();
            if (catalog.containsKey(product)) {
                int maxAvailable = catalog.get(product);
                int actual = (Math.random() < reliability)
                        ? Math.min(qty, maxAvailable)
                        : Math.min(qty, maxAvailable) / 2;
                delivered.put(product, actual);
                System.out.printf("[Поставщик %s] Привёз %s: %d шт.%n",
                        name, product.getName(), actual);
            }
        }
        return delivered;
    }
}

//  СКЛАД (расширенный — с временем работы
class Warehouse {
    private int warehouseId;
    private String name;
    private double x;
    private double y;
    private int workStart; // час начала (0..24)
    private int workEnd;   // час конца (0..24)
    private Map<Product, Integer> stock;
    private final List<Order> orders = new ArrayList<>();
    private final List<Picker> pickers = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();

    public Warehouse(int warehouseId, String name, double x, double y,
                     int workStart, int workEnd) {
        this.warehouseId = warehouseId;
        this.name = name;
        this.x = x;
        this.y = y;
        this.workStart = workStart;
        this.workEnd = workEnd;
        this.stock = new HashMap<>();
    }

    public int getWarehouseId() { return warehouseId; }
    public String getName() { return name; }
    public double[] getCoords() { return new double[]{x, y}; }
    public Map<Product, Integer> getStock() { return Collections.unmodifiableMap(stock); }
    public List<Order> getOrders() { return Collections.unmodifiableList(orders); }

    // --- Время работы ---
    public int getWorkStart() { return workStart; }
    public int getWorkEnd() { return workEnd; }

    public boolean isOpen(int currentHour) {
        if (workStart < workEnd) {
            return currentHour >= workStart && currentHour < workEnd;
        } else {
            // Ночная смена (например, 22..6)
            return currentHour >= workStart || currentHour < workEnd;
        }
    }

    public int getStock(Product product) {
        return stock.getOrDefault(product, 0);
    }

    public void orderFromSupplier(Supplier supplier, Map<Product, Integer> requested) {
        System.out.printf("%n[Склад %s] Заказываю у %s...%n", name, supplier.getName());
        Map<Product, Integer> delivered = supplier.deliver(requested);
        for (Map.Entry<Product, Integer> e : delivered.entrySet()) {
            stock.merge(e.getKey(), e.getValue(), Integer::sum);
            System.out.printf("%s: +%d шт. (всего: %d)%n",
                    e.getKey().getName(), e.getValue(), stock.get(e.getKey()));
        }
    }

    public void decreaseStock(Product product, int qty) {
        if (stock.containsKey(product)) {
            int newVal = stock.get(product) - qty;
            if (newVal <= 0) stock.remove(product);
            else stock.put(product, newVal);
        }
    }

    public void addPicker(Picker picker) { pickers.add(picker); }
    public void addCourier(Courier courier) { couriers.add(courier); }

    public Picker getAvailablePicker() {
        for (Picker p : pickers) if (p.isAvailable()) return p;
        return null;
    }

    public Courier getAvailableCourier() {
        for (Courier c : couriers) if (c.isAvailable()) return c;
        return null;
    }

    public int getPendingOrders() {
        int count = 0;
        for (Order o : orders) {
            if (!o.getStatus().equals("delivered") && !o.getStatus().equals("cancelled"))
                count++;
        }
        return count;
    }

    // --- Расстояние до пользователя ---
    public double distanceTo(double[] userCoords) {
        double dx = x - userCoords[0];
        double dy = y - userCoords[1];
        return Math.sqrt(dx * dx + dy * dy);
    }

    // --- Проверка наличия товаров ---
    public Map<Product, Integer> getMissingItems(Map<Product, Integer> items) {
        Map<Product, Integer> missing = new HashMap<>();
        for (Map.Entry<Product, Integer> e : items.entrySet()) {
            int available = getStock(e.getKey());
            if (available < e.getValue()) {
                missing.put(e.getKey(), e.getValue() - available);
            }
        }
        return missing;
    }

    // --- Обработка заказа с диалогом клиента ---
    public boolean acceptOrderWithDialog(Order order, Scanner scanner) {
        System.out.printf("%n[Склад %s] Принимаю заказ #%d...%n", name, order.getOrderId());

        Map<Product, Integer> missing = getMissingItems(order.getItems());

        if (!missing.isEmpty()) {
            System.out.println("Не хватает товаров:");
            for (Map.Entry<Product, Integer> e : missing.entrySet()) {
                System.out.printf("    %s: не хватает %d шт.%n",
                        e.getKey().getName(), e.getValue());
            }

            // Диалог с клиентом
            System.out.print("  Продолжить заказ без недостающих товаров? (да/нет): ");
            String answer = scanner.nextLine().trim().toLowerCase();

            if (answer.equals("нет") || answer.equals("n") || answer.equals("no")) {
                System.out.println("Клиент отказался от заказа");
                order.cancel();
                return false;
            }

            // Удаляем недостающие товары из заказа
            for (Product p : missing.keySet()) {
                int available = getStock(p);
                if (available == 0) {
                    order.removeItem(p);
                } else {
                    // Оставляем сколько есть — упрощение
                    // В реальной системе можно уменьшить количество
                }
            }
        }

        if (order.getItems().isEmpty()) {
            System.out.println("Заказ отменён — нет товаров");
            order.cancel();
            return false;
        }

        order.setStatus("assembling");
        order.setAssignedWarehouse(this);
        orders.add(order);
        System.out.printf("Заказ #%d принят складом %s%n", order.getOrderId(), name);
        return true;
    }

    public void processOrder(Order order) {
        Picker picker = getAvailablePicker();
        if (picker == null) {
            System.out.printf("Нет свободных сборщиков для заказа #%d%n", order.getOrderId());
            return;
        }
        order.setPicker(picker);
        picker.pickOrder(order);

        for (Map.Entry<Product, Integer> e : order.getItems().entrySet()) {
            decreaseStock(e.getKey(), e.getValue());
        }

        Courier courier = getAvailableCourier();
        if (courier == null) {
            System.out.printf("Нет свободных курьеров для заказа #%d%n", order.getOrderId());
            return;
        }

        // Проверка неявки курьера (вероятность 20%)
        if (Math.random() < 0.2) {
            System.out.printf("Курьер %s не явился! Назначаем штраф.%n", courier.getName());
            courier.markNoShow();
            courier.applyPenalty(500);
            // Ищем другого курьера
            courier = getAvailableCourier();
            if (courier == null) {
                System.out.printf("Нет других свободных курьеров для заказа #%d%n", order.getOrderId());
                return;
            }
        }

        order.setCourier(courier);
        order.setStatus("delivering");

        double deliveryTime = courier.deliverOrder(order, getCoords(), order.getUser().getCoords());
        order.setStatus("delivered");
        System.out.printf("Заказ #%d доставлен пользователю %s%n",
                order.getOrderId(), order.getUser().getName());

        courier.returnToWarehouse(deliveryTime);
    }

    public void showStock() {
        System.out.printf("%n[Склад %s] Текущие стоки:%n", name);
        if (stock.isEmpty()) {
            System.out.println("  (пусто)");
            return;
        }
        for (Map.Entry<Product, Integer> e : stock.entrySet()) {
            System.out.printf("  %s: %d шт.%n", e.getKey().getName(), e.getValue());
        }
    }

    @Override
    public String toString() {
        return String.format("Warehouse(%d, '%s', coords=(%.0f,%.0f), работа: %d:00-%d:00)",
                warehouseId, name, x, y, workStart, workEnd);
    }
}

// ============================================================
//  МЕНЕДЖЕР СКЛАДОВ
// ============================================================
class WarehouseManager {
    private final List<Warehouse> warehouses;

    public WarehouseManager(List<Warehouse> warehouses) {
        this.warehouses = new ArrayList<>(warehouses);
    }

    public List<Warehouse> getWarehouses() { return Collections.unmodifiableList(warehouses); }

    /**
     * Выбирает лучший склад для заказа.
     * Критерии:
     * 1. Склад открыт
     * 2. Имеет хотя бы часть товаров
     * 3. Минимальное расстояние до пользователя
     * 4. Минимальная очередь заказов
     */
    public Warehouse selectBestWarehouse(Order order, int currentHour) {
        double[] userCoords = order.getUser().getCoords();

        Warehouse best = null;
        double bestScore = Double.MAX_VALUE;

        for (Warehouse w : warehouses) {
            // 1. Проверка времени работы
            if (!w.isOpen(currentHour)) {
                System.out.printf("  [Склад %s] закрыт (работает %d:00-%d:00)%n",
                        w.getName(), w.getWorkStart(), w.getWorkEnd());
                continue;
            }

            // 2. Проверка наличия товаров
            Map<Product, Integer> missing = w.getMissingItems(order.getItems());
            int missingCount = missing.size();
            int totalItems = order.getItems().size();

            // Если вообще ничего нет — пропускаем
            if (missingCount == totalItems) {
                System.out.printf("  [Склад %s] нет ни одного товара из заказа%n", w.getName());
                continue;
            }

            // 3. Расчёт "скоринга" склада
            double distance = w.distanceTo(userCoords);
            int pendingOrders = w.getPendingOrders();

            // Формула: чем меньше — тем лучше
            // distance * 10 + pendingOrders * 100 + missingCount * 50
            double score = distance * 10 + pendingOrders * 100 + missingCount * 50;

            System.out.printf("  [Склад %s] score=%.1f (расст=%.1f, очередь=%d, нехватка=%d)%n",
                    w.getName(), score, distance, pendingOrders, missingCount);

            if (score < bestScore) {
                bestScore = score;
                best = w;
            }
        }

        if (best == null) {
            System.out.println("Нет подходящих складов для заказа");
        } else {
            System.out.printf("Выбран склад: %s%n", best.getName());
        }

        return best;
    }
}

import java.util.Scanner;

public class lab3_task2 {

    public static void runTests() {
        System.out.println("=".repeat(60));
        System.out.println("  ТЕСТЫ ЗАДАНИЯ 2");
        System.out.println("=".repeat(60));

        // Тест 1: Время работы склада
        Warehouse w1 = new Warehouse(1, "Склад1", 50, 50, 9, 18);
        assert w1.isOpen(10) == true;
        assert w1.isOpen(20) == false;
        System.out.println("✓ Тест 1: Время работы склада");

        // Тест 2: Ночная смена
        Warehouse w2 = new Warehouse(2, "Ночной", 30, 30, 22, 6);
        assert w2.isOpen(23) == true;
        assert w2.isOpen(3) == true;
        assert w2.isOpen(12) == false;
        System.out.println("✓ Тест 2: Ночная смена склада");

        // Тест 3: Менеджер складов
        Warehouse w3 = new Warehouse(3, "Склад3", 10, 10, 0, 24);
        WarehouseManager manager = new WarehouseManager(List.of(w1, w2, w3));
        assert manager.getWarehouses().size() == 3;
        System.out.println("✓ Тест 3: Менеджер складов создан");

        // Тест 4: Выбор лучшего склада
        Product p1 = new Product(1, "Молоко", 80);
        User user = new User(1, "Иван", 15, 15); // близко к w3
        Order order = new Order(user, Map.of(p1, 2));

        w1.orderFromSupplier(new Supplier(1, "S1", Map.of(p1, 100), 1.0), Map.of(p1, 50));
        w3.orderFromSupplier(new Supplier(1, "S1", Map.of(p1, 100), 1.0), Map.of(p1, 50));

        Warehouse best = manager.selectBestWarehouse(order, 12); // в 12:00 w2 закрыт
        assert best == w3; // w3 ближе (10,10) vs (50,50)
        System.out.println("✓ Тест 4: Выбран ближайший склад");

        // Тест 5: Неявка курьера
        Courier c = new Courier("ТестКурьер");
        c.markNoShow();
        assert c.isNoShow() == true;
        c.applyPenalty(500);
        assert c.getPenalty() == 500;
        System.out.println("✓ Тест 5: Штраф за неявку");

        // Тест 6: Расстояние
        double dist = w1.distanceTo(new double[]{50, 50});
        assert dist == 0.0;
        System.out.println("✓ Тест 6: Расстояние рассчитано верно");

        System.out.println("\n" + "=".repeat(60));
        System.out.println("  ВСЕ ТЕСТЫ ПРОЙДЕНЫ ✓");
        System.out.println("=".repeat(60));
    }

    public static void demo() {
        System.out.println("\n\n");
        System.out.println("=".repeat(60));
        System.out.println("  ДЕМО ЗАДАНИЯ 2 — НЕСКОЛЬКО СКЛАДОВ");
        System.out.println("=".repeat(60));

        Scanner scanner = new Scanner(System.in);

        // Товары
        Product milk = new Product(1, "Молоко", 80);
        Product bread = new Product(2, "Хлеб", 50);
        Product apples = new Product(3, "Яблоки", 120);
        Product juice = new Product(4, "Сок", 95);

        // Три склада с разным временем работы
        Warehouse w1 = new Warehouse(1, "Центральный", 50, 50, 9, 18);   // 9:00-18:00
        Warehouse w2 = new Warehouse(2, "Северный", 20, 80, 10, 22);    // 10:00-22:00
        Warehouse w3 = new Warehouse(3, "Южный", 80, 20, 0, 24);        // 24/7

        WarehouseManager manager = new WarehouseManager(List.of(w1, w2, w3));

        // Поставщик
        Supplier supplier = new Supplier(1, "ФудСупплай",
                Map.of(milk, 500, bread, 500, apples, 500, juice, 500), 1.0);

        // Пополняем склады
        w1.orderFromSupplier(supplier, Map.of(milk, 30, bread, 40, apples, 20));
        w2.orderFromSupplier(supplier, Map.of(milk, 20, juice, 50));
        w3.orderFromSupplier(supplier, Map.of(apples, 60, bread, 30, juice, 40));

        // Работники на каждом складе
        Picker p1 = new Picker("Сборщик Алексей");
        Picker p2 = new Picker("Сборщик Мария");
        Picker p3 = new Picker("Сборщик Иван");

        Courier c1 = new Courier("Курьер Борис");
        Courier c2 = new Courier("Курьер Виктор");
        Courier c3 = new Courier("Курьер Анна");

        w1.addPicker(p1); w1.addCourier(c1);
        w2.addPicker(p2); w2.addCourier(c2);
        w3.addPicker(p3); w3.addCourier(c3);

        p1.startShift(8); p2.startShift(8); p3.startShift(8);
        c1.startShift(8); c2.startShift(8); c3.startShift(8);

        // Пользователи
        User user1 = new User(1, "Иван Петров", 55, 55);  // близко к w1
        User user2 = new User(2, "Анна Сидорова", 25, 75); // близко к w2
        User user3 = new User(3, "Пётр Иванов", 85, 25);   // близко к w3

        int currentHour = 14; // 14:00 — все склады открыты

        // Заказ 1
        Order order1 = new Order(user1, Map.of(milk, 2, bread, 1));
        System.out.printf("%n%s создаёт заказ: %s%n", user1, order1);
        Warehouse selected1 = manager.selectBestWarehouse(order1, currentHour);
        if (selected1 != null) {
            if (selected1.acceptOrderWithDialog(order1, scanner)) {
                selected1.processOrder(order1);
            }
        }

        // Заказ 2
        Order order2 = new Order(user2, Map.of(juice, 3, milk, 1));
        System.out.printf("%n%s создаёт заказ: %s%n", user2, order2);
        Warehouse selected2 = manager.selectBestWarehouse(order2, currentHour);
        if (selected2 != null) {
            if (selected2.acceptOrderWithDialog(order2, scanner)) {
                selected2.processOrder(order2);
            }
        }

        // Заказ 3 — пользователь близко к w3
        Order order3 = new Order(user3, Map.of(apples, 5, bread, 2));
        System.out.printf("%n%s создаёт заказ: %s%n", user3, order3);
        Warehouse selected3 = manager.selectBestWarehouse(order3, currentHour);
        if (selected3 != null) {
            if (selected3.acceptOrderWithDialog(order3, scanner)) {
                selected3.processOrder(order3);
            }
        }

        // Показываем стоки всех складов
        for (Warehouse w : manager.getWarehouses()) {
            w.showStock();
        }

        // Завершаем смены
        System.out.println("\n--- Завершение смен ---");
        p1.endShift(); p2.endShift(); p3.endShift();
        c1.endShift(); c2.endShift(); c3.endShift();

        scanner.close();
    }

    public static void main(String[] args) {
        runTests();
        demo();
    }
}
