package leverx.homework.onlineshopsb.service;

import leverx.homework.onlineshopsb.dao.ConcurHashMapProductDao;
import leverx.homework.onlineshopsb.model.Product;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentMap;

@Service
public class Warehouse {

    private final ConcurHashMapProductDao stock;

    public Warehouse(ConcurHashMapProductDao stock) {
        this.stock = stock;
    }

    public void reduceStock(Product product, Integer quantity) {
        synchronized (this) {
            stock.reduceStock(product, quantity);
            System.out.println("WAREHOUSE || Reduced " + quantity + " x " + product.getName());
        }
    }

    public ConcurrentMap<Product, Integer> getStock() {
        return stock.getAll();
    }

    public ConcurHashMapProductDao getStockProduct() {
        return stock;
    }

    public int getProductQuantity(Product product) {
        synchronized (this) {
            return stock.getAll().getOrDefault(product, 0);
        }
    }

    public Product getProductByIndex(int index) {
        return stock.getAll().keySet()
                .stream()
                .skip(index - 1)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Product with index " + index + " not found"));
    }
}
