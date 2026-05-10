package quiz.model;

import java.io.Serializable;


public abstract class Question implements Gradable, Serializable {

    private static final long serialVersionUID = 1L;


    private int    id;
    private String questionText;
    private String subject;
    private int    difficultyLevel; // 1=Easy, 2=Medium, 3=Hard
    private int    marks;
    private String hint;


    public Question(int id, String questionText, String subject,
                    int difficultyLevel, int marks, String hint) {
        this.id              = id;
        this.questionText    = questionText;
        this.subject         = subject;
        this.difficultyLevel = difficultyLevel;
        this.marks           = marks;
        this.hint            = hint;
    }

    public abstract void display();

    public abstract String getQuestionType();

    public abstract String toFileString();

    @Override
    public int getMarks() { return marks; }

    @Override
    public String getHint() { return hint; }

    public int    getId()              { return id; }
    public String getQuestionText()    { return questionText; }
    public String getSubject()         { return subject; }
    public int    getDifficultyLevel() { return difficultyLevel; }

    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public void setSubject(String subject)           { this.subject = subject; }
    public void setDifficultyLevel(int level)        { this.difficultyLevel = level; }
    public void setMarks(int marks)                  { this.marks = marks; }
    public void setHint(String hint)                 { this.hint = hint; }

    public String getDifficultyLabel() {
        return switch (difficultyLevel) {
            case 1  -> "Easy";
            case 2  -> "Medium";
            case 3  -> "Hard";
            default -> "Unknown";
        };
    }

    @Override
    public String toString() {
        return String.format("[%s] Q%d (%s | %s | %d marks): %s",
                getQuestionType(), id, subject, getDifficultyLabel(), marks, questionText);
    }
}
