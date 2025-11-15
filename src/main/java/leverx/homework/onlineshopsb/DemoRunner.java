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

        Customer alice = (Customer) userFactory.createUser(UserType.CLIENT, "Alice");
        Customer bob = (Customer) userFactory.createUser(UserType.CLIENT, "Bob");
        Customer charlie = (Customer) userFactory.createUser(UserType.CLIENT, "Charlie");

        Thread t1 = new Thread(() -> {
            Map<Product, Integer> items = new HashMap<>();
            items.put(warehouse.getProductByIndex(1), 1);
            items.put(warehouse.getProductByIndex(3), 2);

            Order order = new Order(alice, items);

            items.put(warehouse.getProductByIndex(2), 3);

            checkOutService.reserveOrder(order);
           // checkOutService.cancelReservation(order);
        }, "AliceThread");

        Thread t2 = new Thread(() -> {
            Map<Product, Integer> items = new HashMap<>();
            items.put(warehouse.getProductByIndex(2), 3);

            checkOutService.placeOrder(new Order(bob, items));
        }, "BobThread");

        Thread t3 = new Thread(() -> {
            Map<Product, Integer> items = new HashMap<>();
            items.put(warehouse.getProductByIndex(1), 5);
            items.put(warehouse.getProductByIndex(4), 1);

            checkOutService.placeOrder(new Order(charlie, items));
        }, "CharlieThread");

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("\n=== FINAL WAREHOUSE STATE ===");
        warehouse.getStock().forEach((p, q) ->
                System.out.printf("%s — %d pcs%n", p.getName(), q));

        checkOutService.shutdown();

        System.out.println("\n=== DEMO FINISHED ===");
    }
}