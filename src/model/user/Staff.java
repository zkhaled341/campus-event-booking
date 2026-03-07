package model.user;

public class Staff extends User {

    public Staff(String id, String name, String email) {
        super(id, name, email, "Staff", 5);
    }

}