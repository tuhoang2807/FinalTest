package Repository;

import model.Cart;
import java.util.Optional;

public interface CartRepository {
    void save(Cart cart);
    Optional<Cart> findById(Long id);
    Optional<Cart> findByUserId(Long userId);
    void update(Cart cart);
    void deleteById(Long id);
}


