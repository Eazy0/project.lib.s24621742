package Service;

import Model.Roles;
import Model.User;
import Repository.UserRepository;
import Exception.AuthenticationException;
import Exception.UserNotFoundException;

public class AuthService {

    private User currentUser;
    private final UserRepository userRepository;

    public void login(String username, String password) {
        if (currentUser != null) {
        throw new AuthenticationException("You are already logged in.");
        }
        User u;
            try {
                u = userRepository.findById(username);
            } catch (UserNotFoundException e) {
                throw new AuthenticationException("Incorrect username or password");
            }
            if (!u.getPassword().equals(password)) {
                throw new AuthenticationException("Incorrect username or password");
            }
            this.currentUser = u;
        }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Roles.ADMIN;
    }

}
