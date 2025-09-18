    package service;

    import Repository.UserRepository;
    import model.User;

    import java.util.Optional;

    public class UserService {
        private final UserRepository userRepository;

        public UserService(UserRepository userRepository) {
            this.userRepository = userRepository;
        }

        public void register(User user) {
            userRepository.save(user);
        }

        public Optional<User> getUserById(Long id) {
            return userRepository.findById(id);
        }

        public Optional<User> getUserByUsername(String username) {
            return userRepository.findByUsername(username);
        }

        public boolean login(String username, String password) {
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
                User user = userOpt.get();
                user.setLoggedIn(true);
                userRepository.update(user);
                return true;
            }
            return false;
        }

        public void logout(Long id) {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setLoggedIn(false);
                userRepository.update(user);
            }
        }

        public void deleteUser(Long id) {
            userRepository.deleteById(id);
        }
    }
