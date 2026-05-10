package quiz.model;

import java.util.List;


public class MCQQuestion extends Question {

    private static final long serialVersionUID = 1L;

    private List<String> options;
    private int          correctOptionIndex;

    public MCQQuestion(int id, String questionText, String subject,
                       int difficultyLevel, int marks, String hint,
                       List<String> options, int correctOptionIndex) {
        super(id, questionText, subject, difficultyLevel, marks, hint);
        this.options             = options;
        this.correctOptionIndex  = correctOptionIndex;
    }


    @Override
    public boolean checkAnswer(String answer) {
        try {
            int chosen = Integer.parseInt(answer.trim()) - 1;
            return chosen == correctOptionIndex;
        } catch (NumberFormatException e) {

            return answer.trim().equalsIgnoreCase(options.get(correctOptionIndex));
        }
    }


    @Override
    public void display() {
        System.out.println("\n  " + getQuestionText());
        for (int i = 0; i < options.size(); i++) {
            System.out.printf("   %d. %s%n", i + 1, options.get(i));
        }
    }

    @Override
    public String getQuestionType() { return "MCQ"; }

    @Override
    public String toFileString() {

        String opts = String.join(",", options);
        return String.format("MCQ|%d|%s|%s|%d|%d|%s|%s|%d",
                getId(), getQuestionText(), getSubject(),
                getDifficultyLevel(), getMarks(), getHint(),
                opts, correctOptionIndex);
    }


    public List<String> getOptions()          { return options; }
    public int          getCorrectOptionIndex() { return correctOptionIndex; }
    public String       getCorrectAnswer()    { return options.get(correctOptionIndex); }
}
