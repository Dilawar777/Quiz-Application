package quiz.model;

import java.io.Serializable;


public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;
    private String passwordHash; // store hashed password (simple SHA-256 here)
    private String fullName;
    private String email;

    public User(String username, String passwordHash, String fullName, String email) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.fullName     = fullName;
        this.email        = email;
    }


    public abstract String getRole();


    public abstract void showDashboard();


    public String getUsername()     { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName()     { return fullName; }
    public String getEmail()        { return email; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email)       { this.email = email; }
    public void setPasswordHash(String hash) { this.passwordHash = hash; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) <%s>", getRole(), username, fullName, email);
    }
}
