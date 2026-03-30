package manager;

import model.user.User;
import java.util.*;

public class UserManager {

    private Map<String, User> users = new HashMap<>();

    public boolean addUser(User user) {
        if (user == null || users.containsKey(user.getUserId()))
            return false;

        users.put(user.getUserId(), user);
        return true;
    }

    public User getUserById(String id) {
        return users.get(id);
    }

    public Collection<User> getAllUsers() {
        return users.values();
    }

    // 🔥 NEW METHOD
    public void clearUsers() {
        users.clear();
    }
}