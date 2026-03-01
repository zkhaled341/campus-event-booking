package manager;
import model.user.*;
import java.util.ArrayList;

public class UserManager {

    private ArrayList<User> users = new ArrayList<>();

    public void addUser(User user){
        users.add(user)
    }
    public User findUserById(String userId){
        for(User currentUser : users){
            if(currentUser.getUserId().equals(userId)){
                return currentUser;
            }
        }
        return null;
    }
    public ArrayList<User> getAllUsers(){
        return users;
    }
}