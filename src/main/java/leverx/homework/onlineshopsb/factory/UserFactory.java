package leverx.homework.onlineshopsb.factory;

import leverx.homework.onlineshopsb.user.Customer;
import leverx.homework.onlineshopsb.user.User;
import leverx.homework.onlineshopsb.user.WarehouseWorker;
import org.springframework.stereotype.Service;

@Service
public class UserFactory {
    public User createUser(UserType type, String name) {
        return switch (type) {
            case CLIENT -> new Customer(name);
            case WORKER -> new WarehouseWorker(name);
        };
    }
}
