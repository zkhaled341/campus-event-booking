package model.user;

public class Staff extends User {

    public Staff(String userId, String name, String email) {
        super(userId, name, email, "Staff", 5);
    }
}