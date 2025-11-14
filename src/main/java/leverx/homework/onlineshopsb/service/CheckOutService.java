package leverx.homework.onlineshopsb.service;

import jakarta.annotation.PostConstruct;
import leverx.homework.onlineshopsb.dao.BlockingQueueOrderDao;
import leverx.homework.onlineshopsb.model.Order;
import leverx.homework.onlineshopsb.model.OrderStatus;
import lombok.Getter;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class CheckOutService {

    private final BlockingQueueOrderDao queueOrder;
    private final Warehouse warehouse;
    private final OrderProcessor orderProcessor;
    @Getter
    private final List<Order> processedOrders = new CopyOnWriteArrayList<>();

    @Getter
    private final List<Order> reservedOrders = new ArrayList<>();

    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private volatile boolean running = true;

    public CheckOutService(BlockingQueueOrderDao queueOrder, Warehouse warehouse, OrderProcessor orderProcessor) {
        this.queueOrder = queueOrder;
        this.warehouse = warehouse;
        this.orderProcessor = orderProcessor;
    }

    @PostConstruct
    private void startOrderProcessing() {
        Runnable worker = () -> {
            while (running) {
                try {
                    Order order = queueOrder.getAll().take();
                    orderProcessor.processOrder(order); // теперь аспект реально срабатывает
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        };

        for (int i = 0; i < 3; i++) {
            executor.submit(worker);
        }

        System.out.println("Checkout service started with 3 workers.");
    }



    public synchronized void placeOrder(Order order) {
        queueOrder.placeOrder(order);
        System.out.println("ADDED TO QUEUE || Order from " + order.getCustomer().name() + " added to queue.");
    }

    @Async
    public void processOrder(Order order) {
        System.out.println("PROCESSING || Processing order from " + order.getCustomer().name() + "...");

        order.getItems().forEach(warehouse::reduceStock);
        order.setStatus(OrderStatus.PROCESSED);

        processedOrders.add(order);

        System.out.println("PROCESSED || Order for " + order.getCustomer().name() +
                " processed successfully (Total: " + order.getTotalPrice() + " BYN)");
    }


    public synchronized void reserveOrder(Order order) {
        order.setStatus(OrderStatus.RESERVED);
        order.getItems().forEach(warehouse::reduceStock);
        reservedOrders.add(order);

        System.out.println("RESERVED || Order for " + order.getCustomer().name() +
                " reserved successfully (Total: " + order.getTotalPrice() + " BYN)");
    }

    public synchronized void cancelReservation(Order order) {
        warehouse.getStockProduct().refillStock(order.getItems());
        reservedOrders.remove(order);
        order.setStatus(OrderStatus.CANCELLED);

        System.out.println("CANCELLED || Reservation for " + order.getCustomer().name() +
                " cancelled, items returned to stock.");
    }

    public void shutdown() {
        running = false;
        executor.shutdownNow();
        System.out.println("Checkout service stopped.");
    }
}
