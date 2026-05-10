package quiz.ui.panels;

import quiz.model.*;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QuizTakingPanel extends JPanel {

    private final QuizAppFrame app;
    private Quiz         currentQuiz;
    private QuizResult   currentResult;
    private List<Question> questions;
    private int          currentIndex;
    private long         startTime;
    private Timer        countdownTimer;
    private int          secondsLeft;
    private JLabel       questionNumLabel, questionTypeLabel, questionText;
    private JPanel       optionsPanel;
    private JLabel       timerLabel, progressLabel;
    private JProgressBar progressBar;
    private JButton      nextBtn, hintBtn;
    private JLabel       hintText;
    private ButtonGroup  radioGroup;

    public QuizTakingPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
            BorderFactory.createEmptyBorder(12,24,12,24)));
        topBar.setPreferredSize(new Dimension(0,60));

        questionNumLabel = Theme.label("Question 1 of 10", Theme.FONT_HEAD, Theme.TEXT_PRI);
        timerLabel       = Theme.label("⏱ --:--", Theme.FONT_HEAD, Theme.WARNING);
        progressLabel    = Theme.label("", Theme.FONT_SMALL, Theme.TEXT_SEC);

        topBar.add(questionNumLabel, BorderLayout.WEST);
        topBar.add(timerLabel,       BorderLayout.CENTER);
        topBar.add(progressLabel,    BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setBackground(Theme.BG_DARK);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0,20));
        card.setBorder(BorderFactory.createEmptyBorder(36,44,36,44));
        card.setPreferredSize(new Dimension(740,460));


        JPanel qHeader = new JPanel(new BorderLayout(10,0));
        qHeader.setOpaque(false);
        questionTypeLabel = Theme.badge("MCQ", Theme.ACCENT.darker());
        progressBar = new JProgressBar(0,1);
        progressBar.setForeground(Theme.ACCENT);
        progressBar.setBackground(Theme.BG_INPUT);
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        progressBar.setPreferredSize(new Dimension(0,6));
        qHeader.add(questionTypeLabel, BorderLayout.WEST);
        qHeader.add(progressBar, BorderLayout.CENTER);

        questionText = new JLabel("<html><body style='width:600px'>Question text here</body></html>");
        questionText.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        questionText.setForeground(Theme.TEXT_PRI);


        optionsPanel = new JPanel();
        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));


        hintBtn  = Theme.button("💡 Show Hint", new Color(0x2D3748));
        hintText = Theme.label("", Theme.FONT_SMALL, Theme.WARNING);
        hintText.setBorder(BorderFactory.createEmptyBorder(0,4,0,0));
        JPanel hintRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hintRow.setOpaque(false);
        hintRow.add(hintBtn);
        hintRow.add(hintText);

        card.add(qHeader,      BorderLayout.NORTH);
        card.add(questionText, BorderLayout.CENTER);
        JPanel lower = new JPanel(new BorderLayout(0,16));
        lower.setOpaque(false);
        lower.add(optionsPanel, BorderLayout.CENTER);
        lower.add(hintRow,      BorderLayout.SOUTH);
        card.add(lower, BorderLayout.SOUTH);
        centerWrap.add(card);
        add(centerWrap, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Theme.BG_CARD);
        bottom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER),
            BorderFactory.createEmptyBorder(14,24,14,24)));

        JButton quitBtn = Theme.button("Quit Quiz", Theme.DANGER);
        quitBtn.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                "Quit? Your current progress will be lost.",
                "Quit Quiz", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                stopTimer();
                app.show(QuizAppFrame.SCREEN_STUDENT_DASH);
            }
        });

        nextBtn = Theme.button("Next Question →", Theme.ACCENT);
        nextBtn.addActionListener(e -> handleNext());

        hintBtn.addActionListener(e -> {
            if (currentIndex < questions.size())
                hintText.setText(questions.get(currentIndex).getHint());
        });

        bottom.add(quitBtn, BorderLayout.WEST);
        bottom.add(nextBtn, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    public void loadQuiz(Quiz quiz) {
        this.currentQuiz   = quiz;
        this.questions     = new ArrayList<>(quiz.getQuestions());
        this.currentIndex  = 0;
        this.currentResult = new QuizResult(
            app.quizService.getNextResultId(),
            app.getCurrentUser().getUsername(),
            quiz.getQuizId(), quiz.getTitle(), quiz.getTotalMarks());
        this.startTime = System.currentTimeMillis();

        if (quiz.getTimeLimitMinutes() > 0) {
            secondsLeft = quiz.getTimeLimitMinutes() * 60;
            startTimer();
        } else {
            timerLabel.setText("⏱ No Limit");
        }
        showQuestion();
    }

    private void startTimer() {
        stopTimer();
        countdownTimer = new Timer(1000, e -> {
            secondsLeft--;
            int m = secondsLeft / 60, s = secondsLeft % 60;
            timerLabel.setText(String.format("⏱ %02d:%02d", m, s));
            timerLabel.setForeground(secondsLeft < 60 ? Theme.DANGER : Theme.WARNING);
            if (secondsLeft <= 0) { stopTimer(); finishQuiz(); }
        });
        countdownTimer.start();
    }

    private void stopTimer() {
        if (countdownTimer != null && countdownTimer.isRunning()) countdownTimer.stop();
    }

    private void showQuestion() {
        if (currentIndex >= questions.size()) { finishQuiz(); return; }

        Question q = questions.get(currentIndex);
        int total  = questions.size();

        questionNumLabel.setText("Question " + (currentIndex + 1) + " of " + total);
        progressLabel.setText("Score so far: " + currentResult.getMarksObtained()
            + " / " + currentResult.getTotalMarks());
        progressBar.setMaximum(total);
        progressBar.setValue(currentIndex);
        questionTypeLabel.setText(" " + q.getQuestionType() + " ");
        questionText.setText("<html><body style='width:600px'>" + q.getQuestionText() + "</body></html>");
        hintText.setText("");
        nextBtn.setText(currentIndex == total - 1 ? "Finish Quiz ✓" : "Next Question →");

        optionsPanel.removeAll();
        radioGroup = new ButtonGroup();

        if (q instanceof MCQQuestion mcq) {
            List<String> opts = mcq.getOptions();
            for (int i = 0; i < opts.size(); i++) {
                JRadioButton rb = styledRadio((i + 1) + ".  " + opts.get(i));
                rb.setActionCommand(String.valueOf(i + 1));
                radioGroup.add(rb);
                optionsPanel.add(rb);
                optionsPanel.add(Box.createVerticalStrut(10));
            }
        } else if (q instanceof TrueFalseQuestion) {
            JRadioButton trueBtn  = styledRadio("True");
            JRadioButton falseBtn = styledRadio("False");
            trueBtn.setActionCommand("true");
            falseBtn.setActionCommand("false");
            radioGroup.add(trueBtn);
            radioGroup.add(falseBtn);
            optionsPanel.add(trueBtn);
            optionsPanel.add(Box.createVerticalStrut(10));
            optionsPanel.add(falseBtn);
        } else {
            JTextField answerField = Theme.field("");
            answerField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            answerField.setName("SA_FIELD");
            answerField.addActionListener(e -> handleNext());
            optionsPanel.add(Theme.label("Type your answer below:", Theme.FONT_SMALL, Theme.TEXT_SEC));
            optionsPanel.add(Box.createVerticalStrut(8));
            optionsPanel.add(answerField);
        }

        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private JRadioButton styledRadio(String text) {
        JRadioButton rb = new JRadioButton(text);
        rb.setFont(Theme.FONT_BODY);
        rb.setForeground(Theme.TEXT_PRI);
        rb.setBackground(Theme.BG_DARK);
        rb.setFocusPainted(false);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return rb;
    }

    private void handleNext() {
        Question q = questions.get(currentIndex);
        String answer = null;

        if (q instanceof ShortAnswerQuestion) {
            // find the text field by name
            for (Component c : optionsPanel.getComponents()) {
                if (c instanceof JTextField tf && "SA_FIELD".equals(tf.getName())) {
                    answer = tf.getText().trim();
                    break;
                }
            }
            if (answer == null || answer.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please type an answer.", "No Answer", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } else {
            ButtonModel sel = radioGroup.getSelection();
            if (sel == null) {
                JOptionPane.showMessageDialog(this,
                    "Please select an answer.", "No Answer", JOptionPane.WARNING_MESSAGE);
                return;
            }
            answer = sel.getActionCommand();
        }

        boolean correct = q.checkAnswer(answer);
        currentResult.recordAnswer(q, answer);

        // Brief feedback flash
        String feedback = correct ? "✅  Correct! +" + q.getMarks() + " marks"
                                  : "❌  Incorrect. Correct: " + correctAnswerText(q);
        Color  fColor   = correct ? Theme.ACCENT2 : Theme.DANGER;
        hintText.setForeground(fColor);
        hintText.setText(feedback);

        currentIndex++;
        Timer delay = new Timer(700, e -> showQuestion());
        delay.setRepeats(false);
        delay.start();
    }

    private String correctAnswerText(Question q) {
        if (q instanceof MCQQuestion m) return m.getCorrectAnswer();
        if (q instanceof TrueFalseQuestion t) return t.getCorrectAnswerText();
        if (q instanceof ShortAnswerQuestion s) return s.getPrimaryAnswer();
        return "N/A";
    }

    private void finishQuiz() {
        stopTimer();
        long secs = (System.currentTimeMillis() - startTime) / 1000;
        currentResult.setTimeTakenSeconds(secs);
        app.quizService.submitResult(currentResult);
        app.getResultPanel().showResult(currentResult, questions);
        app.show(QuizAppFrame.SCREEN_RESULT);
    }
}
