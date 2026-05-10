package quiz.model;


public class TrueFalseQuestion extends Question {

    private static final long serialVersionUID = 1L;

    private boolean correctAnswer; // true = "True", false = "False"

    public TrueFalseQuestion(int id, String questionText, String subject,
                              int difficultyLevel, int marks, String hint,
                              boolean correctAnswer) {
        super(id, questionText, subject, difficultyLevel, marks, hint);
        this.correctAnswer = correctAnswer;
    }

    @Override
    public boolean checkAnswer(String answer) {
        String a = answer.trim().toLowerCase();
        boolean studentAnswer;
        if (a.equals("true") || a.equals("t") || a.equals("1")) {
            studentAnswer = true;
        } else if (a.equals("false") || a.equals("f") || a.equals("2")) {
            studentAnswer = false;
        } else {
            return false; // invalid input
        }
        return studentAnswer == correctAnswer;
    }


    @Override
    public void display() {
        System.out.println("\n  " + getQuestionText());
        System.out.println("   1. True");
        System.out.println("   2. False");
    }

    @Override
    public String getQuestionType() { return "True/False"; }

    @Override
    public String toFileString() {
        return String.format("TF|%d|%s|%s|%d|%d|%s|%b",
                getId(), getQuestionText(), getSubject(),
                getDifficultyLevel(), getMarks(), getHint(), correctAnswer);
    }


    public boolean isCorrectAnswer() { return correctAnswer; }
    public String  getCorrectAnswerText() { return correctAnswer ? "True" : "False"; }
}
