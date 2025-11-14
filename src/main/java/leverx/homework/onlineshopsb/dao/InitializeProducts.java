package leverx.homework.onlineshopsb.dao;

import jakarta.annotation.PostConstruct;
import leverx.homework.onlineshopsb.model.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class InitializeProducts {

    private final ConcurHashMapProductDao productDao;

    public InitializeProducts(ConcurHashMapProductDao productDao) {
        this.productDao = productDao;
    }

    @PostConstruct
    public void initialize() {
        productDao.addProduct(new Product("Laptop", BigDecimal.valueOf(1200)), 20);
        productDao.addProduct(new Product("Tablet", BigDecimal.valueOf(800)), 50);
        productDao.addProduct(new Product("Mouse", BigDecimal.valueOf(10)), 100);
        productDao.addProduct(new Product("KeyBoard", BigDecimal.valueOf(50)), 70);
    }
}
