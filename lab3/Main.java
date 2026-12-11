import java.time.LocalTime;
import java.util.*;

//  АБСТРАКТНЫЙ КЛАСС РАБОТНИКА
abstract class Worker {
    private static final int HOURLY_RATE = 300; // рублей в час

    private String name;
    private double shiftHours;
    private long shiftStartTime; // timestamp в мс
    private boolean onShift;
    private double earned;
    private boolean busy;

    public Worker(String name) {
        this.name = name;
        this.onShift = false;
        this.busy = false;
        this.earned = 0.0;
    }

    // Геттеры и сеттеры
    public String getName() { return name; }

    public double getShiftHours() { return shiftHours; }
    public void setShiftHours(double hours) {
        if (hours <= 0 || hours > 24)
            throw new IllegalArgumentException("Смена: 0 < hours <= 24");
        this.shiftHours = hours;
    }

    public boolean isOnShift() { return onShift; }
    public boolean isBusy() { return busy; }
    public void setBusy(boolean busy) { this.busy = busy; }
    public double getEarned() { return earned; }
    protected void setEarned(double earned) { this.earned = earned; }

    // Собственные методы
    public void startShift(double hours) {
        setShiftHours(hours);
        shiftStartTime = System.currentTimeMillis();
        onShift = true;
        busy = false;
        System.out.printf("[%s] Начал смену на %.1f ч.%n", name, hours);
    }

    public double endShift() {
        if (!onShift) return 0.0;
        // Для симуляции используем заданные часы, а не реальное время
        double salary = shiftHours * HOURLY_RATE;
        earned += salary;
        onShift = false;
        busy = false;
        System.out.printf("[%s] Смена окончена. Заработано: %.0f руб. (всего: %.0f руб.)%n",
                name, salary, earned);
        return salary;
    }

    public boolean isAvailable() {
        return onShift && !busy;
    }

    public abstract String doWork();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "('" + name + "', " +
                (onShift ? "на смене" : "не на смене") +
                (busy ? ", занят" : "") + ")";
    }
}

//  СБОРЩИК (КЛАДОВЩИК)
class Picker extends Worker {
    private static final int PICK_TIME_PER_ITEM = 45; // секунд

    public Picker(String name) {
        super(name);
    }

    @Override
    public String doWork() {
        return "[" + getName() + "] Сборщик готов к сборке заказа.";
    }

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

//  КУРЬЕР
class Courier extends Worker {
    private static final int SPEED = 30;          // сек на 1 ед. расстояния
    private static final int EXIT_TIME = 60;      // сек на выход
    private static final int HANDOVER_TIME = 60;  // сек на выдачу

    private double penalty;

    public Courier(String name) {
        super(name);
        this.penalty = 0.0;
    }

    public double getPenalty() { return penalty; }
    public void setPenalty(double penalty) {
        if (penalty < 0) throw new IllegalArgumentException("Штраф >= 0");
        this.penalty = penalty;
    }

    @Override
    public String doWork() {
        return "[" + getName() + "] Курьер готов к доставке.";
    }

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
        System.out.printf("[%s] Возвращаюсь на склад. Время: %.0fс%n",
                getName(), deliveryTime);
        return deliveryTime;
    }

    public void applyPenalty(double amount) {
        penalty += amount;
        setEarned(getEarned() - amount);
        System.out.printf("[%s] ШТРАФ: %.0f руб. (баланс: %.0f руб.)%n",
                getName(), amount, getEarned());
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
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return String.format("Product(%d, '%s', %.0fр)", productId, name, price);
    }
}

//  ПОЛЬЗОВАТЕЛЬ
class User {
    private int userId;
    private String name;
    private double x; // 1..100
    private double y; // 1..100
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

    public void addOrder(Order order) {
        orders.add(order);
    }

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
    private Map<Product, Integer> items; // Product -> quantity
    private String status; // created, assembling, delivering, delivered, cancelled
    private Picker picker;
    private Courier courier;
    private double totalPrice;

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
    public void setStatus(String status) {
        Set<String> valid = Set.of("created", "assembling", "delivering", "delivered", "cancelled");
        if (!valid.contains(status))
            throw new IllegalArgumentException("Недопустимый статус: " + status);
        this.status = status;
    }
    public Picker getPicker() { return picker; }
    public void setPicker(Picker picker) { this.picker = picker; }
    public Courier getCourier() { return courier; }
    public void setCourier(Courier courier) { this.courier = courier; }
    public double getTotalPrice() { return totalPrice; }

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
            sb.append(e.getKey().getName()).append("*").append(e.getValue());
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
    private Map<Product, Integer> catalog; // Product -> max quantity
    private double reliability; // 0..1

    public Supplier(int supplierId, String name, Map<Product, Integer> catalog, double reliability) {
        this.supplierId = supplierId;
        this.name = name;
        this.catalog = new HashMap<>(catalog);
        this.reliability = reliability;
    }

    public int getSupplierId() { return supplierId; }
    public String getName() { return name; }
    public Map<Product, Integer> getCatalog() { return Collections.unmodifiableMap(catalog); }

    public Map<Product, Integer> deliver(Map<Product, Integer> requested) {
        Map<Product, Integer> delivered = new HashMap<>();
        for (Map.Entry<Product, Integer> entry : requested.entrySet()) {
            Product product = entry.getKey();
            int qty = entry.getValue();
            if (catalog.containsKey(product)) {
                int maxAvailable = catalog.get(product);
                int actual;
                if (Math.random() < reliability) {
                    actual = Math.min(qty, maxAvailable);
                } else {
                    actual = Math.min(qty, maxAvailable) / 2;
                }
                delivered.put(product, actual);
                System.out.printf("[Поставщик %s] Привёз %s: %d шт.%n",
                        name, product.getName(), actual);
            }
        }
        return delivered;
    }

    @Override
    public String toString() {
        return String.format("Supplier(%d, '%s')", supplierId, name);
    }
}

//  СКЛАД
class Warehouse {
    private int warehouseId;
    private String name;
    private double x;
    private double y;
    private int workStart; // час
    private int workEnd;   // час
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
    public List<Picker> getPickers() { return Collections.unmodifiableList(pickers); }
    public List<Courier> getCouriers() { return Collections.unmodifiableList(couriers); }

    public int getStock(Product product) {
        return stock.getOrDefault(product, 0);
    }

    public void orderFromSupplier(Supplier supplier, Map<Product, Integer> requested) {
        System.out.printf("%n[Склад %s] Заказываю у %s...%n", name, supplier.getName());
        Map<Product, Integer> delivered = supplier.deliver(requested);
        for (Map.Entry<Product, Integer> e : delivered.entrySet()) {
            stock.merge(e.getKey(), e.getValue(), Integer::sum);
            System.out.printf("  → %s: +%d шт. (всего: %d)%n",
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

    public boolean acceptOrder(Order order) {
        System.out.printf("%n[Склад %s] Принимаю заказ #%d...%n", name, order.getOrderId());

        List<Object[]> missing = new ArrayList<>();
        for (Map.Entry<Product, Integer> e : order.getItems().entrySet()) {
            int available = getStock(e.getKey());
            if (available < e.getValue()) {
                missing.add(new Object[]{e.getKey(), e.getValue(), available});
            }
        }

        if (!missing.isEmpty()) {
            System.out.println("  Не хватает товаров:");
            for (Object[] m : missing) {
                Product p = (Product) m[0];
                System.out.printf("    %s: нужно %d, есть %d%n",
                        p.getName(), m[1], m[2]);
            }
            // Задание 1: убираем из заказа то, чего нет
            for (Object[] m : missing) {
                Product p = (Product) m[0];
                int available = (int) m[2];
                if (available == 0) {
                    order.removeItem(p);
                }
            }
        }

        if (order.getItems().isEmpty()) {
            System.out.println("   Заказ отменён — нет товаров");
            order.cancel();
            return false;
        }

        order.setStatus("assembling");
        orders.add(order);
        System.out.printf("   Заказ #%d принят%n", order.getOrderId());
        return true;
    }

    public void processOrder(Order order) {
        Picker picker = getAvailablePicker();
        if (picker == null) {
            System.out.printf("   Нет свободных сборщиков для заказа #%d%n", order.getOrderId());
            return;
        }
        order.setPicker(picker);
        picker.pickOrder(order);

        for (Map.Entry<Product, Integer> e : order.getItems().entrySet()) {
            decreaseStock(e.getKey(), e.getValue());
        }

        Courier courier = getAvailableCourier();
        if (courier == null) {
            System.out.printf("   Нет свободных курьеров для заказа #%d%n", order.getOrderId());
            return;
        }
        order.setCourier(courier);
        order.setStatus("delivering");

        double deliveryTime = courier.deliverOrder(order, getCoords(), order.getUser().getCoords());
        order.setStatus("delivered");
        System.out.printf("   Заказ #%d доставлен пользователю %s%n",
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
        return String.format("Warehouse(%d, '%s', coords=(%.0f,%.0f))",
                warehouseId, name, x, y);
    }
}


//  MAIN — тесты и демо
public class DeliverySystemDemo {

    public static void runTests() {
        System.out.println("=".repeat(60));
        System.out.println("  ТЕСТЫ СИСТЕМЫ ДОСТАВКИ");
        System.out.println("=".repeat(60));

        // Тест 1: Товары
        Product p1 = new Product(1, "Молоко", 80);
        Product p2 = new Product(2, "Хлеб", 50);
        Product p3 = new Product(3, "Яблоки", 120);
        assert p1.getName().equals("Молоко");
        assert p1.getPrice() == 80;
        assert p2.getProductId() == 2;
        System.out.println(" Тест 1: Товары созданы корректно");

        // Тест 2: Пользователь
        User user = new User(1, "Иван", 30, 40);
        assert user.getName().equals("Иван");
        assert user.getCoords()[0] == 30;
        assert user.getCoords()[1] == 40;
        System.out.println(" Тест 2: Пользователь создан корректно");

        // Тест 3: Склад
        Warehouse warehouse = new Warehouse(1, "Центральный", 50, 50, 0, 24);
        assert warehouse.getName().equals("Центральный");
        assert warehouse.getCoords()[0] == 50;
        System.out.println(" Тест 3: Склад создан корректно");

        // Тест 4: Пополнение склада
        Supplier supplier = new Supplier(1, "ФудСупплай",
                Map.of(p1, 100, p2, 200, p3, 150), 1.0);
        warehouse.orderFromSupplier(supplier, Map.of(p1, 50, p2, 100, p3, 80));
        assert warehouse.getStock(p1) == 50;
        assert warehouse.getStock(p2) == 100;
        assert warehouse.getStock(p3) == 80;
        System.out.println(" Тест 4: Склад пополнен корректно");

        // Тест 5: Работники
        Picker picker = new Picker("Сборщик Алексей");
        Courier courier = new Courier("Курьер Борис");
        warehouse.addPicker(picker);
        warehouse.addCourier(courier);
        picker.startShift(8);
        courier.startShift(8);
        assert picker.isOnShift();
        assert courier.isOnShift();
        assert picker.isAvailable();
        System.out.println(" Тест 5: Работники на смене");

        // Тест 6: Заказ
        Order order = new Order(user, Map.of(p1, 2, p2, 1));
        assert order.getOrderId() == 1;
        assert order.getTotalPrice() == 2 * 80 + 1 * 50; // 210
        assert order.getStatus().equals("created");
        System.out.println(" Тест 6: Заказ создан корректно");

        // Тест 7: Приём заказа
        boolean accepted = warehouse.acceptOrder(order);
        assert accepted;
        assert order.getStatus().equals("assembling");
        System.out.println(" Тест 7: Заказ принят складом");

        // Тест 8: Обработка заказа
        warehouse.processOrder(order);
        assert order.getStatus().equals("delivered");
        assert order.getPicker() != null;
        assert order.getCourier() != null;
        System.out.println("Тест 8: Заказ обработан и доставлен");

        // Тест 9: Стоки уменьшились
        assert warehouse.getStock(p1) == 48;
        assert warehouse.getStock(p2) == 99;
        System.out.println("Тест 9: Стоки уменьшены корректно");

        // Тест 10: Время доставки
        double deliveryTime = courier.calculateDeliveryTime(
                new double[]{50, 50}, new double[]{30, 40});
        double distance = Math.sqrt(Math.pow(50 - 30, 2) + Math.pow(50 - 40, 2));
        double expected = 60 + distance * 30 + 60;
        assert Math.abs(deliveryTime - expected) < 0.01;
        System.out.printf(" Тест 10: Время доставки рассчитано верно (%.1fс)%n", deliveryTime);

        // Тест 11: Зарплата
        picker.endShift();
        courier.endShift();
        assert picker.getEarned() == 8 * 300;
        assert courier.getEarned() == 8 * 300;
        System.out.println(" Тест 11: Зарплата рассчитана верно");

        // Тест 12: Штраф
        Courier courier2 = new Courier("Курьер Виктор");
        courier2.applyPenalty(500);
        assert courier2.getPenalty() == 500;
        System.out.println(" Тест 12: Штраф назначен корректно");

        // Тест 13: Приватность (компилятор не даст обратиться к private полям)
        // user.name = "Хакер"; // не скомпилируется
        System.out.println(" Тест 13: Приватные поля защищены (проверка на этапе компиляции)");

        System.out.println("\n" + "=".repeat(60));
        System.out.println("  ВСЕ ТЕСТЫ ПРОЙДЕНЫ ✓");
        System.out.println("=".repeat(60));
    }

    public static void demo() {
        System.out.println("\n\n");
        System.out.println("=".repeat(60));
        System.out.println("  ДЕМО РАБОТЫ СИСТЕМЫ");
        System.out.println("=".repeat(60));

        Product milk = new Product(1, "Молоко", 80);
        Product bread = new Product(2, "Хлеб", 50);
        Product apples = new Product(3, "Яблоки", 120);
        Product juice = new Product(4, "Сок", 95);

        Warehouse warehouse = new Warehouse(1, "Центральный склад", 50, 50, 0, 24);

        Supplier supplier = new Supplier(1, "ФудСупплай",
                Map.of(milk, 100, bread, 200, apples, 150, juice, 80), 1.0);
        warehouse.orderFromSupplier(supplier,
                Map.of(milk, 50, bread, 100, apples, 80, juice, 40));

        Picker picker1 = new Picker("Сборщик Алексей");
        Picker picker2 = new Picker("Сборщик Мария");
        Courier courier1 = new Courier("Курьер Борис");
        Courier courier2 = new Courier("Курьер Виктор");

        warehouse.addPicker(picker1);
        warehouse.addPicker(picker2);
        warehouse.addCourier(courier1);
        warehouse.addCourier(courier2);

        picker1.startShift(8);
        picker2.startShift(6);
        courier1.startShift(8);
        courier2.startShift(4);

        User user1 = new User(1, "Иван Петров", 30, 40);
        User user2 = new User(2, "Анна Сидорова", 80, 20);

        Order order1 = new Order(user1, Map.of(milk, 2, bread, 1, apples, 3));
        user1.addOrder(order1);
        System.out.printf("%n%s создаёт заказ: %s%n", user1, order1);
        if (warehouse.acceptOrder(order1)) {
            warehouse.processOrder(order1);
        }

        Order order2 = new Order(user2, Map.of(juice, 2, milk, 1));
        user2.addOrder(order2);
        System.out.printf("%n%s создаёт заказ: %s%n", user2, order2);
        if (warehouse.acceptOrder(order2)) {
            warehouse.processOrder(order2);
        }

        warehouse.showStock();

        System.out.println("\n--- Завершение смен ---");
        picker1.endShift();
        picker2.endShift();
        courier1.endShift();
        courier2.endShift();
    }

    public static void main(String[] args) {
        runTests();
        demo();
    }
}
