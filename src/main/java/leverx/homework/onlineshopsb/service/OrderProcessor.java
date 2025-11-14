package leverx.homework.onlineshopsb.service;

import leverx.homework.onlineshopsb.model.Order;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class OrderProcessor {
    private final CheckOutService checkOutService;

    public OrderProcessor(@Lazy CheckOutService checkOutService) {
        this.checkOutService = checkOutService;
    }

    public void processOrder(Order order) {
        checkOutService.processOrder(order); // теперь вызов идёт через Spring-прокси
    }
}
