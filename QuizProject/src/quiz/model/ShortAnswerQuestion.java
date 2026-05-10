package quiz.model;

import java.util.Arrays;
import java.util.List;

public class ShortAnswerQuestion extends Question {

    private static final long serialVersionUID = 1L;

    private List<String> acceptableAnswers;

    public ShortAnswerQuestion(int id, String questionText, String subject,
                                int difficultyLevel, int marks, String hint,
                                List<String> acceptableAnswers) {
        super(id, questionText, subject, difficultyLevel, marks, hint);
        this.acceptableAnswers = acceptableAnswers;
    }

    @Override
    public boolean checkAnswer(String answer) {
        String normalised = answer.trim().toLowerCase();
        return acceptableAnswers.stream()
                .anyMatch(a -> a.trim().equalsIgnoreCase(normalised));
    }

    @Override
    public void display() {
        System.out.println("\n  " + getQuestionText());
        System.out.print("  Your answer: ");
    }

    @Override
    public String getQuestionType() { return "Short Answer"; }

    @Override
    public String toFileString() {
        String ans = String.join(";", acceptableAnswers);
        return String.format("SA|%d|%s|%s|%d|%d|%s|%s",
                getId(), getQuestionText(), getSubject(),
                getDifficultyLevel(), getMarks(), getHint(), ans);
    }

    public List<String> getAcceptableAnswers() { return acceptableAnswers; }
    public String       getPrimaryAnswer()     { return acceptableAnswers.get(0); }
}
