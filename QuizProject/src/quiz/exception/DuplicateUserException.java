package quiz.exception;


public class DuplicateUserException extends Exception {
    public DuplicateUserException(String msg)              { super(msg); }
    public DuplicateUserException(String msg, Throwable t) { super(msg, t); }
}
