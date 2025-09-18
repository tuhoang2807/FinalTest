package Repository;

import model.User;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    void update(User user);
    void deleteById(Long id);
}
