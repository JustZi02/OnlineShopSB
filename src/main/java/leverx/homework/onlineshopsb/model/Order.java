package leverx.homework.onlineshopsb.model;

import leverx.homework.onlineshopsb.user.Customer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class Order {
    private final Customer customer;
    private final Map<Product, Integer> items;
    private OrderStatus status = OrderStatus.PENDING;

    public BigDecimal getTotalPrice() {
        return items.entrySet().stream()
                .map(e -> e.getKey().getPrice().multiply(BigDecimal.valueOf(e.getValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
