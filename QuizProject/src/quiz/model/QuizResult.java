package quiz.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;


public class QuizResult implements Serializable, Comparable<QuizResult> {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private int    resultId;
    private String studentUsername;
    private int    quizId;
    private String quizTitle;

    private Map<Integer, String>  studentAnswers;
    private Map<Integer, Boolean> correct;

    private int           totalMarks;
    private int           marksObtained;
    private LocalDateTime attemptedAt;
    private long          timeTakenSeconds;

    public QuizResult(int resultId, String studentUsername,
                      int quizId, String quizTitle, int totalMarks) {
        this.resultId        = resultId;
        this.studentUsername = studentUsername;
        this.quizId          = quizId;
        this.quizTitle       = quizTitle;
        this.totalMarks      = totalMarks;
        this.marksObtained   = 0;
        this.attemptedAt     = LocalDateTime.now();
        this.studentAnswers  = new LinkedHashMap<>();
        this.correct         = new LinkedHashMap<>();
    }

    public void recordAnswer(Question question, String answer) {
        studentAnswers.put(question.getId(), answer);
        boolean isCorrect = question.checkAnswer(answer);
        correct.put(question.getId(), isCorrect);
        if (isCorrect) marksObtained += question.getMarks();
    }

    public double getPercentage() {
        return totalMarks == 0 ? 0 : (marksObtained * 100.0 / totalMarks);
    }

    public String getGrade() {
        double pct = getPercentage();
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        return "F";
    }

    public boolean isPassed() { return getPercentage() >= 60; }

    public int getCorrectCount() {
        return (int) correct.values().stream().filter(v -> v).count();
    }

    public void printSummary() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("           QUIZ RESULT SUMMARY");
        System.out.println("═".repeat(50));
        System.out.printf("  Student  : %s%n", studentUsername);
        System.out.printf("  Quiz     : %s (ID: %d)%n", quizTitle, quizId);
        System.out.printf("  Attempted: %s%n", attemptedAt.format(FMT));
        System.out.printf("  Time Taken: %d min %d sec%n",
                timeTakenSeconds / 60, timeTakenSeconds % 60);
        System.out.println("─".repeat(50));
        System.out.printf("  Score    : %d / %d%n", marksObtained, totalMarks);
        System.out.printf("  Correct  : %d / %d questions%n",
                getCorrectCount(), studentAnswers.size());
        System.out.printf("  Percentage: %.1f%%%n", getPercentage());
        System.out.printf("  Grade    : %s%n", getGrade());
        System.out.printf("  Status   : %s%n", isPassed() ? "✓ PASSED" : "✗ FAILED");
        System.out.println("═".repeat(50));
    }

    @Override
    public int compareTo(QuizResult other) {
        return Double.compare(other.getPercentage(), this.getPercentage());
    }

    public int    getResultId()        { return resultId; }
    public String getStudentUsername() { return studentUsername; }
    public int    getQuizId()          { return quizId; }
    public String getQuizTitle()       { return quizTitle; }
    public int    getTotalMarks()      { return totalMarks; }
    public int    getMarksObtained()   { return marksObtained; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
    public long   getTimeTakenSeconds()   { return timeTakenSeconds; }
    public Map<Integer, String>  getStudentAnswers() { return studentAnswers; }
    public Map<Integer, Boolean> getCorrect()        { return correct; }

    public void setTimeTakenSeconds(long t)    { this.timeTakenSeconds = t; }
    public void setAttemptedAt(LocalDateTime d) { this.attemptedAt = d; }

    @Override
    public String toString() {
        return String.format("Result[%d] %s | Quiz:%d | %d/%d (%.1f%%) | %s",
                resultId, studentUsername, quizId,
                marksObtained, totalMarks, getPercentage(), getGrade());
    }
}
