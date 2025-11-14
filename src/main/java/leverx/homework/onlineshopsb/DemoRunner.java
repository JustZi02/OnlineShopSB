package leverx.homework.onlineshopsb;


import leverx.homework.onlineshopsb.factory.UserFactory;
import leverx.homework.onlineshopsb.factory.UserType;
import leverx.homework.onlineshopsb.model.Order;
import leverx.homework.onlineshopsb.model.Product;
import leverx.homework.onlineshopsb.service.CheckOutService;
import leverx.homework.onlineshopsb.service.Warehouse;
import leverx.homework.onlineshopsb.user.Customer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class DemoRunner implements CommandLineRunner {

    private final UserFactory userFactory;
    private final Warehouse warehouse;
    private final CheckOutService checkOutService;

    public DemoRunner(UserFactory userFactory, Warehouse warehouse, CheckOutService checkOutService) {
        this.userFactory = userFactory;
        this.warehouse = warehouse;
        this.checkOutService = checkOutService;
    }

    @Override
    public void run(String... args) throws Exception {

        // === Создание пользователей ===
        Customer alice = (Customer) userFactory.createUser(UserType.CLIENT, "Alice");
        Customer bob = (Customer) userFactory.createUser(UserType.CLIENT, "Bob");
        Customer charlie = (Customer) userFactory.createUser(UserType.CLIENT, "Charlie");

        // === Поток 1 (Alice): резерв + отмена ===
        Thread t1 = new Thread(() -> {
            Map<Product, Integer> items = new HashMap<>();
            items.put(warehouse.getProductByIndex(1), 1);
            items.put(warehouse.getProductByIndex(3), 2);

            //Order order = new Order(alice, items);

            items.put(warehouse.getProductByIndex(2), 3);

            checkOutService.placeOrder(new Order(alice, items));
           /* checkOutService.reserveOrder(order);
            checkOutService.cancelReservation(order);*/
        }, "AliceThread");

        // === Поток 2 (Bob): оформление заказа ===
        Thread t2 = new Thread(() -> {
            Map<Product, Integer> items = new HashMap<>();
            items.put(warehouse.getProductByIndex(2), 3);

            checkOutService.placeOrder(new Order(bob, items));
        }, "BobThread");

        // === Поток 3 (Charlie): оформление заказа ===
        Thread t3 = new Thread(() -> {
            Map<Product, Integer> items = new HashMap<>();
            items.put(warehouse.getProductByIndex(1), 5);
            items.put(warehouse.getProductByIndex(4), 1);

            checkOutService.placeOrder(new Order(charlie, items));
        }, "CharlieThread");

        // === Запуск ===
        t1.start();
        t2.start();
        t3.start();

        // === Ожидаем завершения ===
        t1.join();
        t2.join();
        t3.join();

        // === Печатаем финальное состояние склада ===
        System.out.println("\n=== FINAL WAREHOUSE STATE ===");
        warehouse.getStock().forEach((p, q) ->
                System.out.printf("%s — %d pcs%n", p.getName(), q));

        // === Останавливаем CheckoutService ===
        checkOutService.shutdown();

        System.out.println("\n=== DEMO FINISHED ===");
    }
}