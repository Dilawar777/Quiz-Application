package quiz.model;

public class Admin extends User {

    private static final long serialVersionUID = 1L;

    private String department;
    private String adminCode;
    public Admin(String username, String passwordHash, String fullName,
                 String email, String department, String adminCode) {
        super(username, passwordHash, fullName, email);
        this.department = department;
        this.adminCode  = adminCode;
    }

    @Override
    public String getRole() { return "Admin"; }

    @Override
    public void showDashboard() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║          ADMIN  DASHBOARD            ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Create New Quiz                  ║");
        System.out.println("║  2. Manage Quizzes                   ║");
        System.out.println("║  3. Add Questions                    ║");
        System.out.println("║  4. View All Results                 ║");
        System.out.println("║  5. Manage Users                     ║");
        System.out.println("║  6. View Statistics                  ║");
        System.out.println("║  7. Logout                           ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    // ── Getters / Setters ───────────────────────────────────────────────────
    public String getDepartment() { return department; }
    public String getAdminCode()  { return adminCode; }

    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return super.toString() + " | Dept: " + department;
    }
}
