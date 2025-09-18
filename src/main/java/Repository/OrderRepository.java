package Repository;
import model.Order;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(Long id);
    List<Order> findByUserId(Long userId);
    void deleteById(Long id);
    void update(Order order);
}
