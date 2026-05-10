package quiz.exception;

public class QuizNotFoundException extends Exception {
    public QuizNotFoundException(String msg)              { super(msg); }
    public QuizNotFoundException(String msg, Throwable t) { super(msg, t); }
}
