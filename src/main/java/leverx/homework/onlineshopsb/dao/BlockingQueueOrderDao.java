package leverx.homework.onlineshopsb.dao;

import leverx.homework.onlineshopsb.model.Order;
import leverx.homework.onlineshopsb.model.OrderStatus;
import org.springframework.stereotype.Repository;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Repository
public class BlockingQueueOrderDao {

    private final BlockingQueue<Order> orders = new LinkedBlockingQueue<>();

    public synchronized void placeOrder(Order order) {
        order.setStatus(OrderStatus.PENDING);
        orders.add(order);
    }

    public BlockingQueue<Order> getAll() {
        return orders;
    }
}