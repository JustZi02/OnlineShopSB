package leverx.homework.onlineshopsb.service;

import leverx.homework.onlineshopsb.model.Order;
import leverx.homework.onlineshopsb.model.Product;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AnalyticsService {

    private final AtomicLong totalOrdersProcessed = new AtomicLong(0);
    private final AtomicLong totalReservations = new AtomicLong(0);
    private final Map<Product, Integer> productSales = new ConcurrentHashMap<>();
    private final Map<Product, Integer> productReservations = new ConcurrentHashMap<>();

    private final Warehouse warehouse;

    public AnalyticsService(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public void trackProcessedOrder(Order order) {
        totalOrdersProcessed.incrementAndGet();
        order.getItems().forEach((product, qty) -> productSales.merge(product, qty, Integer::sum));
    }


    public void trackReservation(Order order) {
        totalReservations.incrementAndGet();
        order.getItems().forEach((product, qty) -> productReservations.merge(product, qty, Integer::sum));
        printReport();
    }

    public void trackReservationCancellation(Order order) {
        totalReservations.decrementAndGet();
        order.getItems().forEach((product, qty) -> productReservations.computeIfPresent(product, (p, q) -> q - qty));
        printReport();
    }

    public void printReport() {
        System.out.println("\n=== REAL-TIME ANALYTICS REPORT ===");
        System.out.println("Total orders processed: " + totalOrdersProcessed.get());
        System.out.println("Total reservations: " + totalReservations.get());

        System.out.println("Top products by sales:");
        productSales.entrySet().stream()
                .sorted(Map.Entry.<Product, Integer>comparingByValue().reversed())
                .limit(3)
                .forEach(e -> System.out.println(" - " + e.getKey().getName() + ": " + e.getValue() + " sold"));

        System.out.println("Top products by reservation:");
        productReservations.entrySet().stream()
                .sorted(Map.Entry.<Product, Integer>comparingByValue().reversed())
                .limit(3)
                .forEach(e -> System.out.println(" - " + e.getKey().getName() + ": " + e.getValue() + " reserved"));

        System.out.println("Top products by reservation (% of stock reserved):");
        productReservations.forEach((product, reservedQty) -> {
            int currentStock = warehouse.getProductQuantity(product);
            int totalQty = reservedQty + currentStock; // исходное количество
            double reservedPercent = totalQty == 0 ? 0 : reservedQty * 100.0 / totalQty;
            System.out.printf(" - %s: %d reserved (%.1f%% of stock)%n",
                    product.getName(), reservedQty, reservedPercent);
        });
        System.out.println("================================\n");
    }
}
