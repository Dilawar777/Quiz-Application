package quiz.model;


public class Student extends User {

    private static final long serialVersionUID = 1L;

    private String studentId;
    private String programme;
    private int    semester;

    public Student(String username, String passwordHash, String fullName,
                   String email, String studentId, String programme, int semester) {
        super(username, passwordHash, fullName, email);
        this.studentId = studentId;
        this.programme = programme;
        this.semester  = semester;
    }

    @Override
    public String getRole() { return "Student"; }

    @Override
    public void showDashboard() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         STUDENT  DASHBOARD           ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Take a Quiz                      ║");
        System.out.println("║  2. View My Results                  ║");
        System.out.println("║  3. View Leaderboard                 ║");
        System.out.println("║  4. View My Profile                  ║");
        System.out.println("║  5. Logout                           ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    public String getStudentId() { return studentId; }
    public String getProgramme() { return programme; }
    public int    getSemester()  { return semester; }

    public void setProgramme(String programme) { this.programme = programme; }
    public void setSemester(int semester)      { this.semester = semester; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | ID: %s | %s Sem %d",
                studentId, programme, semester);
    }
}
