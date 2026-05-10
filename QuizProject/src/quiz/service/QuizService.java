package quiz.service;

import quiz.exception.InvalidInputException;
import quiz.exception.QuizNotFoundException;
import quiz.model.*;
import quiz.util.FileManager;

import java.util.*;
import java.util.stream.Collectors;


public class QuizService {

    private List<Quiz>       quizzes;
    private List<QuizResult> results;
    private int              nextQuizId;
    private int              nextResultId;
    private int              nextQuestionId;

    public QuizService() {
        this.quizzes        = FileManager.loadQuizzes();
        this.results        = FileManager.loadResults();
        this.nextQuizId     = quizzes.stream().mapToInt(Quiz::getQuizId).max().orElse(0) + 1;
        this.nextResultId   = results.stream().mapToInt(QuizResult::getResultId).max().orElse(0) + 1;
        this.nextQuestionId = quizzes.stream()
                .flatMap(q -> q.getQuestions().stream())
                .mapToInt(Question::getId).max().orElse(0) + 1;

        if (quizzes.isEmpty()) seedSampleQuiz();
    }


    private void seedSampleQuiz() {
        Quiz q = createQuiz("Java OOP Fundamentals", "Object-Oriented Programming", "admin", 30);

        addMCQQuestion(q, "Which keyword is used to inherit a class in Java?",
                "OOP", 1, 2, "Think about parent-child relationship",
                Arrays.asList("implements", "extends", "inherits", "uses"), 1);

        addMCQQuestion(q, "Which of the following is NOT a pillar of OOP?",
                "OOP", 2, 2, "There are 4 pillars of OOP",
                Arrays.asList("Encapsulation", "Polymorphism", "Compilation", "Inheritance"), 2);

        addMCQQuestion(q, "What is the output of: System.out.println(10 / 3)?",
                "Java Basics", 1, 2, "Integer division in Java",
                Arrays.asList("3.33", "3", "4", "3.0"), 1);

        addMCQQuestion(q, "Which collection does NOT allow duplicate elements?",
                "Collections", 2, 3, "Think about sets vs lists",
                Arrays.asList("ArrayList", "LinkedList", "HashSet", "Stack"), 2);

        addTrueFalseQuestion(q, "An abstract class cannot be instantiated directly in Java.",
                "OOP", 1, 1, "Consider what 'abstract' means", true);

        addTrueFalseQuestion(q, "Java supports multiple inheritance through classes.",
                "OOP", 2, 1, "Think about the diamond problem", false);

        addTrueFalseQuestion(q, "The 'final' keyword can be applied to variables, methods, and classes.",
                "Java Basics", 1, 1, "Think of all final use cases", true);

        addShortAnswerQuestion(q, "What keyword is used to call the superclass constructor?",
                "OOP", 1, 2, "It's also used to call superclass methods",
                Arrays.asList("super", "Super", "SUPER"));

        addShortAnswerQuestion(q, "Which Java keyword prevents a method from being overridden?",
                "OOP", 2, 2, "It also makes a variable a constant",
                Arrays.asList("final", "Final", "FINAL"));

        addShortAnswerQuestion(q, "What is the root class of all Java classes?",
                "Java Basics", 1, 2, "Every class extends this by default",
                Arrays.asList("Object", "object", "java.lang.Object"));

        saveAll();
        System.out.println("[System] Sample quiz created: '" + q.getTitle() + "'");
    }

    public Quiz createQuiz(String title, String subject, String createdBy, int timeLimitMin) {
        Quiz q = new Quiz(nextQuizId++, title, subject, createdBy, timeLimitMin);
        quizzes.add(q);
        FileManager.log(createdBy, "CREATED quiz: " + title);
        return q;
    }

    public Quiz getQuiz(int quizId) throws QuizNotFoundException {
        return quizzes.stream()
                .filter(q -> q.getQuizId() == quizId)
                .findFirst()
                .orElseThrow(() -> new QuizNotFoundException("Quiz not found with ID: " + quizId));
    }

    public void deleteQuiz(int quizId, String adminUser) throws QuizNotFoundException {
        Quiz q = getQuiz(quizId);
        quizzes.remove(q);
        FileManager.saveQuizzes(quizzes);
        FileManager.log(adminUser, "DELETED quiz: " + q.getTitle());
    }

    public void toggleActive(int quizId) throws QuizNotFoundException {
        Quiz q = getQuiz(quizId);
        q.setActive(!q.isActive());
        FileManager.saveQuizzes(quizzes);
    }

    public List<Quiz> getAllQuizzes()    { return new ArrayList<>(quizzes); }
    public List<Quiz> getActiveQuizzes() {
        return quizzes.stream().filter(Quiz::isActive).collect(Collectors.toList());
    }

    public MCQQuestion addMCQQuestion(Quiz quiz, String text, String subject,
                                      int difficulty, int marks, String hint,
                                      List<String> options, int correctIdx) {
        MCQQuestion q = new MCQQuestion(nextQuestionId++, text, subject,
                difficulty, marks, hint, options, correctIdx);
        quiz.addQuestion(q);
        return q;
    }

    public TrueFalseQuestion addTrueFalseQuestion(Quiz quiz, String text, String subject,
                                                   int difficulty, int marks, String hint,
                                                   boolean correct) {
        TrueFalseQuestion q = new TrueFalseQuestion(nextQuestionId++, text, subject,
                difficulty, marks, hint, correct);
        quiz.addQuestion(q);
        return q;
    }

    public ShortAnswerQuestion addShortAnswerQuestion(Quiz quiz, String text, String subject,
                                                       int difficulty, int marks, String hint,
                                                       List<String> answers) {
        ShortAnswerQuestion q = new ShortAnswerQuestion(nextQuestionId++, text, subject,
                difficulty, marks, hint, answers);
        quiz.addQuestion(q);
        return q;
    }


    public QuizResult submitResult(QuizResult result) {
        results.add(result);
        FileManager.saveResults(results);
        FileManager.log(result.getStudentUsername(),
                String.format("COMPLETED quiz '%s' | Score: %d/%d | Grade: %s",
                        result.getQuizTitle(),
                        result.getMarksObtained(), result.getTotalMarks(),
                        result.getGrade()));
        return result;
    }

    public int getNextResultId() { return nextResultId++; }

    public List<QuizResult> getResultsByStudent(String username) {
        return results.stream()
                .filter(r -> r.getStudentUsername().equals(username))
                .sorted()
                .collect(Collectors.toList());
    }

    public List<QuizResult> getResultsByQuiz(int quizId) {
        return results.stream()
                .filter(r -> r.getQuizId() == quizId)
                .sorted()
                .collect(Collectors.toList());
    }

    public List<QuizResult> getAllResults() {
        List<QuizResult> sorted = new ArrayList<>(results);
        Collections.sort(sorted);
        return sorted;
    }

    /** Top N students by average percentage across all quizzes. */
    public List<Map.Entry<String, Double>> getLeaderboard(int topN) {
        Map<String, List<Double>> perStudent = new HashMap<>();
        for (QuizResult r : results) {
            perStudent.computeIfAbsent(r.getStudentUsername(), k -> new ArrayList<>())
                      .add(r.getPercentage());
        }
        return perStudent.entrySet().stream()
                .map(e -> Map.entry(e.getKey(),
                        e.getValue().stream().mapToDouble(d -> d).average().orElse(0.0)))
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(topN)
                .collect(Collectors.toList());
    }


    public void printStatistics() {
        System.out.println("\n── SYSTEM STATISTICS ──────────────────────────");
        System.out.printf("  Total quizzes  : %d%n", quizzes.size());
        System.out.printf("  Active quizzes : %d%n", getActiveQuizzes().size());
        System.out.printf("  Total attempts : %d%n", results.size());
        if (!results.isEmpty()) {
            double avgScore = results.stream()
                    .mapToDouble(QuizResult::getPercentage).average().orElse(0);
            long passed = results.stream().filter(QuizResult::isPassed).count();
            System.out.printf("  Average score  : %.1f%%%n", avgScore);
            System.out.printf("  Pass rate      : %.1f%%%n", (passed * 100.0 / results.size()));
        }
        System.out.println("───────────────────────────────────────────────");
    }

    public void saveAll() {
        FileManager.saveQuizzes(quizzes);
        FileManager.saveResults(results);
    }
}
