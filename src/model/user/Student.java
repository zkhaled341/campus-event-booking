package model.user;

public class Student extends User {

    public Student(String userId, String name, String email) {
        super(userId, name, email, "Student", 3);
    }
}