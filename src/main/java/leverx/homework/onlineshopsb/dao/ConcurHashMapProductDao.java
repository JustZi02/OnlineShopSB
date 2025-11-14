package leverx.homework.onlineshopsb.dao;

import leverx.homework.onlineshopsb.model.Product;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ConcurHashMapProductDao {

    private final ConcurrentHashMap<Product, Integer> products = new ConcurrentHashMap<>();

    public void addProduct(Product product, Integer quantity) {
        synchronized (this) {
            products.put(product, quantity);
            System.out.printf("WAREHOUSE || Added %s x %s to warehouse%n", quantity, product.getName());
        }
    }

    public ConcurrentHashMap<Product, Integer> getAll() {
        return products;
    }

    public void refillStock(Map<Product, Integer> newProducts) {
        synchronized (this) {
            newProducts.forEach((product, quantity) ->
                    products.merge(product, quantity, Integer::sum)
            );
            System.out.println("WAREHOUSE || Added batch of products to warehouse");
        }
    }

    public void reduceStock(Product product, Integer quantity) {
        synchronized (this) {
            products.computeIfPresent(product, (p, currentQty) -> {
                int newQty = currentQty - quantity;
                if (newQty < 0) {
                    System.out.println("We are out of stock now: " + p.getName());
                    return 0;
                }
                return newQty;
            });
        }
    }
}

