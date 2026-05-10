package quiz.model;


public interface Gradable {

    boolean checkAnswer(String answer);


    int getMarks();


    String getHint();
}
