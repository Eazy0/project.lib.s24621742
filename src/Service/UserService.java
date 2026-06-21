package Service;

import Model.User;
import Repository.UserRepository;

public class UserService extends BaseService {

    private final UserRepository userRepository;

    public UserService(AuthService auth, UserRepository userRepository) {
        super(auth);
        this.userRepository = userRepository;
    }

    public void add(User user) {
        requireAdmin();

        if (user.getUserName() == null || user.getUserName().isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        for (User existing : userRepository.findAll()) {
            if (existing.getUserName().equals(user.getUserName())) {
                throw new IllegalArgumentException(
                        "A user with username '" + user.getUserName() + "' already exists.");
            }
        }

        userRepository.add(user);
    }

    public void remove(String username) {
        requireAdmin();
        userRepository.remove(username);
    }
}
