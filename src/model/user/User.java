package model.user;

public class User {

    protected String userId;
    protected String name;
    protected String email;
    protected String userType;
    protected int maxBookings;

    public User(String userId, String name, String email, String userType, int maxBookings) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.userType = userType;
        this.maxBookings = maxBookings;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getUserType() { return userType; }
    public int getMaxBookings() { return maxBookings; }

    @Override
    public String toString() {
        return userId + " | " + name + " | " + email + " | " + userType;
    }
}