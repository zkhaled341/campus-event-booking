package manager;

import model.user.*;
import java.util.*;

public class UserManager {
    // Map to store users for O(1) lookup by ID
    private Map<String, User> users = new HashMap<>();

    public boolean addUser(User user) {
        if (user == null || users.containsKey(user.getUserId())) {
            return false;
        }
        users.put(user.getUserId(), user);
        return true;
    }

    // THIS IS THE METHOD YOUR ERROR IS LOOKING FOR
    public User getUserById(String userId) {
        return users.get(userId);
    }

    public Collection<User> getAllUsers() {
        return users.values();
    }
}