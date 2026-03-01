package model.user;

public class User {
    protected String userId;
    protected String name;
    protected String email;
    protected String userType;

    public User(String userId, String name, String email, String userType) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.userType = userType;
    }
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getUserType() { return userType; }

    @Override
    public String toString() {
        return userId + " | " + name + " | " + email + " | " +userType;
    }
}