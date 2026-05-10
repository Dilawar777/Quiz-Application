package quiz.service;

import quiz.exception.DuplicateUserException;
import quiz.exception.InvalidInputException;
import quiz.exception.UserNotFoundException;
import quiz.model.Admin;
import quiz.model.Student;
import quiz.model.User;
import quiz.util.FileManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for all user-related operations.
 * Demonstrates: Encapsulation, exception handling, collections
 */
public class UserService {

    private List<User> users;

    public UserService() {
        this.users = FileManager.loadUsers();
        if (users.isEmpty()) seedDefaultUsers();
    }

    /** Create default admin + one demo student if no data file exists. */
    private void seedDefaultUsers() {
        Admin admin = new Admin(
                "admin",
                FileManager.hashPassword("admin123"),
                "System Administrator", "admin@quiz.edu",
                "Computer Science", "ADM001");
        Student demo = new Student(
                "student1",
                FileManager.hashPassword("pass123"),
                "Ali Hassan", "ali@quiz.edu",
                "CS-2021-001", "BS Computer Science", 4);
        users.add(admin);
        users.add(demo);
        FileManager.saveUsers(users);
        System.out.println("[System] Default users created.");
    }

    public User login(String username, String password)
            throws UserNotFoundException {
        String hash = FileManager.hashPassword(password);
        return users.stream()
                .filter(u -> u.getUsername().equals(username)
                          && u.getPasswordHash().equals(hash))
                .findFirst()
                .orElseThrow(() -> new UserNotFoundException(
                        "Invalid username or password."));
    }

    public Student registerStudent(String username, String password,
                                   String fullName, String email,
                                   String studentId, String programme,
                                   int semester)
            throws DuplicateUserException, InvalidInputException {

        validateRegistration(username, password, email);
        if (userExists(username))
            throw new DuplicateUserException("Username '" + username + "' is already taken.");

        Student s = new Student(username,
                FileManager.hashPassword(password),
                fullName, email, studentId, programme, semester);
        users.add(s);
        FileManager.saveUsers(users);
        FileManager.log(username, "REGISTERED as Student");
        return s;
    }

    public Admin registerAdmin(String username, String password,
                               String fullName, String email,
                               String department, String adminCode)
            throws DuplicateUserException, InvalidInputException {

        validateRegistration(username, password, email);
        if (userExists(username))
            throw new DuplicateUserException("Username '" + username + "' is already taken.");

        Admin a = new Admin(username,
                FileManager.hashPassword(password),
                fullName, email, department, adminCode);
        users.add(a);
        FileManager.saveUsers(users);
        FileManager.log(username, "REGISTERED as Admin");
        return a;
    }

    private void validateRegistration(String username, String password, String email)
            throws InvalidInputException {
        if (username == null || username.trim().length() < 3)
            throw new InvalidInputException("Username must be at least 3 characters.");
        if (password == null || password.length() < 6)
            throw new InvalidInputException("Password must be at least 6 characters.");
        if (email == null || !email.contains("@"))
            throw new InvalidInputException("Invalid email address.");
    }

    public boolean userExists(String username) {
        return users.stream().anyMatch(u -> u.getUsername().equals(username));
    }

    public Optional<User> findUser(String username) {
        return users.stream().filter(u -> u.getUsername().equals(username)).findFirst();
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        for (User u : users) if (u instanceof Student) list.add((Student) u);
        return list;
    }

    public List<Admin> getAllAdmins() {
        List<Admin> list = new ArrayList<>();
        for (User u : users) if (u instanceof Admin) list.add((Admin) u);
        return list;
    }

    public List<User> getAllUsers() { return new ArrayList<>(users); }

    public void updatePassword(String username, String oldPassword, String newPassword)
            throws UserNotFoundException, InvalidInputException {
        login(username, oldPassword); // verify old password
        if (newPassword == null || newPassword.length() < 6)
            throw new InvalidInputException("New password must be at least 6 characters.");
        findUser(username).ifPresent(u -> {
            u.setPasswordHash(FileManager.hashPassword(newPassword));
        });
        FileManager.saveUsers(users);
        FileManager.log(username, "PASSWORD CHANGED");
    }

    public void deleteUser(String username) throws UserNotFoundException {
        User u = findUser(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
        users.remove(u);
        FileManager.saveUsers(users);
        FileManager.log("SYSTEM", "DELETED user: " + username);
    }
}
