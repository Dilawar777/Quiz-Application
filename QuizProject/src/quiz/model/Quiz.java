package quiz.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class Quiz implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private int              quizId;
    private String           title;
    private String           subject;
    private String           createdBy;        // admin username
    private LocalDateTime    createdAt;
    private int              timeLimitMinutes; // 0 = no limit
    private boolean          isActive;
    private List<Question>   questions;        // polymorphic collection

    public Quiz(int quizId, String title, String subject,
                String createdBy, int timeLimitMinutes) {
        this.quizId           = quizId;
        this.title            = title;
        this.subject          = subject;
        this.createdBy        = createdBy;
        this.createdAt        = LocalDateTime.now();
        this.timeLimitMinutes = timeLimitMinutes;
        this.isActive         = true;
        this.questions        = new ArrayList<>();
    }

    public void addQuestion(Question q)    { questions.add(q); }
    public void removeQuestion(int qId)    { questions.removeIf(q -> q.getId() == qId); }

    public Question getQuestion(int qId) {
        return questions.stream()
                .filter(q -> q.getId() == qId)
                .findFirst().orElse(null);
    }

    // ── Computed properties ────────────────────────────────────────────────
    public int getTotalMarks() {
        return questions.stream().mapToInt(Question::getMarks).sum();
    }

    public int getQuestionCount() { return questions.size(); }

    /** Return passing mark (60 % of total). */
    public int getPassingMark() { return (int) Math.ceil(getTotalMarks() * 0.6); }

    public void displayInfo() {
        System.out.println("─".repeat(50));
        System.out.printf(" Quiz   : %s (ID: %d)%n", title, quizId);
        System.out.printf(" Subject: %s%n", subject);
        System.out.printf(" Created: %s by %s%n", createdAt.format(FMT), createdBy);
        System.out.printf(" Questions: %d  |  Total Marks: %d  |  Pass: %d%n",
                questions.size(), getTotalMarks(), getPassingMark());
        System.out.printf(" Time Limit: %s%n",
                timeLimitMinutes > 0 ? timeLimitMinutes + " min" : "None");
        System.out.printf(" Status: %s%n", isActive ? "Active" : "Inactive");
        System.out.println("─".repeat(50));
    }

    // ── Getters / Setters ───────────────────────────────────────────────────
    public int           getQuizId()           { return quizId; }
    public String        getTitle()            { return title; }
    public String        getSubject()          { return subject; }
    public String        getCreatedBy()        { return createdBy; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public int           getTimeLimitMinutes() { return timeLimitMinutes; }
    public boolean       isActive()            { return isActive; }
    public List<Question> getQuestions()       { return questions; }

    public void setTitle(String title)             { this.title = title; }
    public void setTimeLimitMinutes(int t)         { this.timeLimitMinutes = t; }
    public void setActive(boolean active)          { this.isActive = active; }
    public void setCreatedAt(LocalDateTime dt)     { this.createdAt = dt; }

    @Override
    public String toString() {
        return String.format("Quiz[%d] \"%s\" | %s | %d Qs | %d marks | %s",
                quizId, title, subject, questions.size(), getTotalMarks(),
                isActive ? "Active" : "Inactive");
    }
}
