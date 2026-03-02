package model.user;

public class Guest extends User {

    public Guest(String userId, String name, String email){
        super(userId, name, email, "Guest", 1);
    }
}