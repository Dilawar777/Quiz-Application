package quiz.util;

import quiz.model.*;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
public class FileManager {

    private static final String DATA_DIR    = "data/";
    private static final String USERS_FILE  = DATA_DIR + "users.dat";
    private static final String QUIZZES_FILE= DATA_DIR + "quizzes.dat";
    private static final String RESULTS_FILE= DATA_DIR + "results.dat";
    private static final String LOG_FILE    = DATA_DIR + "activity.log";

    static {
        new File(DATA_DIR).mkdirs();
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> loadList(String filePath) {
        File f = new File(filePath);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(f))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[FileManager] Could not load " + filePath + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static <T> void saveList(String filePath, List<T> list) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.err.println("[FileManager] Could not save " + filePath + ": " + e.getMessage());
        }
    }

    public static List<User> loadUsers()           { return loadList(USERS_FILE); }
    public static void       saveUsers(List<User> u) { saveList(USERS_FILE, u); }

    public static List<Quiz> loadQuizzes()             { return loadList(QUIZZES_FILE); }
    public static void       saveQuizzes(List<Quiz> q) { saveList(QUIZZES_FILE, q); }

    public static List<QuizResult> loadResults()                  { return loadList(RESULTS_FILE); }
    public static void             saveResults(List<QuizResult> r) { saveList(RESULTS_FILE, r); }

    public static void log(String username, String action) {
        String entry = String.format("[%s] USER=%s | %s%n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                username, action);
        try (FileWriter fw = new FileWriter(LOG_FILE, true)) {
            fw.write(entry);
        } catch (IOException e) {
            System.err.println("[FileManager] Log write failed: " + e.getMessage());
        }
    }

    public static List<String> readRecentLogs(int n) {
        File f = new File(LOG_FILE);
        if (!f.exists()) return Collections.emptyList();
        try {
            List<String> lines = Files.readAllLines(f.toPath());
            int start = Math.max(0, lines.size() - n);
            return lines.subList(start, lines.size());
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }

    public static void exportResultsToText(List<QuizResult> results, String filename) {
        String path = DATA_DIR + filename;
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("QUIZ APPLICATION — RESULTS EXPORT");
            pw.println("Generated: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            pw.println("=".repeat(60));
            for (QuizResult r : results) {
                pw.printf("%-20s | Quiz: %-25s | %d/%d | %.1f%% | %s%n",
                        r.getStudentUsername(), r.getQuizTitle(),
                        r.getMarksObtained(), r.getTotalMarks(),
                        r.getPercentage(), r.getGrade());
            }
            System.out.println("[FileManager] Results exported to " + path);
        } catch (IOException e) {
            System.err.println("[FileManager] Export failed: " + e.getMessage());
        }
    }
}
