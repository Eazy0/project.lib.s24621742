package Repository;

import Exception.UserNotFoundException;
import Model.User;

import java.util.ArrayList;
import java.util.List;

public class UserRepository implements Repository<User, String> {

private final List<User> users = new ArrayList<>();

    public UserRepository() {
    }

    @Override

    public void add(User item) {
        users.add(item);
    }

    @Override

    public void remove(String username) {
        User user = findById(username);
        users.remove(user);
    }

    @Override

    public void clear() {
        users.clear();
    }

    @Override

    public User findById(String username) {
        for (User user : users) {
            if (user.getUserName().equals(username)) {
                return user;
            }
        } throw new UserNotFoundException("No user found with username " + username);
    }

    @Override

    public List<User> findAll() {
        return new ArrayList<>(users);
    }
}
