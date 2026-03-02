package manager;

import model.user.*;
import java.util.*;

/**
 * UserManager
 * ------------
 * Responsible for:
 * - Storing all users in the system
 * - Adding new users
 * - Retrieving users by ID
 *
 * Uses a HashMap for O(1) lookup time by userId.
 */
public class UserManager {

    //HashMap used for fast lookup of users by their unique ID
    //Key   -> userId
    //Value -> User object
    private Map<String, User> users = new HashMap<>();

    /**
     * addUser()
     * ----------
     * Adds a new user to the system.
     * Validation:
     * - User cannot be null
     * - User ID must be unique (no duplicates allowed)
     *
     * Returns true if successfully added.
     */
    public boolean addUser(User user) {

        //Prevent null users or duplicate IDs
        if (user == null || users.containsKey(user.getUserId())) {
            return false;
        }

        //Store user in HashMap
        users.put(user.getUserId(), user);

        return true;
    }

    /**
     * getUserById()
     * --------------
     * Retrieves a user using their unique ID.
     * O(1) lookup thanks to HashMap.
     *
     * Returns:
     * - User object if found
     * - null if user does not exist
     */
    public User getUserById(String userId) {
        return users.get(userId);
    }

    /**
     * getAllUsers()
     * --------------
     * Returns a collection of all users.
     * Used for display or iteration purposes.
     */
    public Collection<User> getAllUsers() {
        return users.values();
    }
}