package quiz.ui.panels;

import quiz.exception.QuizNotFoundException;
import quiz.model.Quiz;
import quiz.ui.QuizAppFrame;
import quiz.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddQuestionPanel extends JPanel {

    private final QuizAppFrame app;
    private JComboBox<String> quizCombo;
    private JComboBox<String> typeCombo;
    private JTextArea   questionTextArea;
    private JTextField  subjectF, hintF;
    private JSpinner    diffS, marksS;
    private JPanel      dynamicPanel;

    // MCQ fields
    private JTextField[] optFields = new JTextField[4];
    private JSpinner     correctOptS;
    // TF fields
    private JRadioButton trueRB, falseRB;
    // SA fields
    private JTextArea    answersArea;

    public AddQuestionPanel(QuizAppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JButton back = Theme.button("← Dashboard", new Color(0x2D3748));
        back.addActionListener(e -> app.show(QuizAppFrame.SCREEN_ADMIN_DASH));
        add(new NavBar(app, "Add Question", back), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Theme.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(24, 60, 24, 60));

        JPanel card = Theme.card();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7,7,7,7);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        row(card, g, 0, "Select Quiz:");
        quizCombo = new JComboBox<>();
        quizCombo.setFont(Theme.FONT_BODY);
        quizCombo.setBackground(Theme.BG_INPUT);
        quizCombo.setForeground(Theme.TEXT_PRI);
        addFull(card, g, 1, quizCombo);

        row(card, g, 2, "Question Type:");
        typeCombo = new JComboBox<>(new String[]{"MCQ","True/False","Short Answer"});
        typeCombo.setFont(Theme.FONT_BODY);
        typeCombo.setBackground(Theme.BG_INPUT);
        typeCombo.setForeground(Theme.TEXT_PRI);
        typeCombo.addActionListener(e -> switchDynamic());
        addFull(card, g, 3, typeCombo);

        row(card, g, 4, "Question Text:");
        questionTextArea = new JTextArea(3, 40);
        questionTextArea.setFont(Theme.FONT_BODY);
        questionTextArea.setBackground(Theme.BG_INPUT);
        questionTextArea.setForeground(Theme.TEXT_PRI);
        questionTextArea.setCaretColor(Theme.ACCENT);
        questionTextArea.setLineWrap(true); questionTextArea.setWrapStyleWord(true);
        questionTextArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(6,10,6,10)));
        g.gridx=0; g.gridy=5; g.gridwidth=2;
        card.add(new JScrollPane(questionTextArea), g); g.gridwidth=1;

        row(card, g, 6, "Subject:"); row2(card, g, 6, "Hint:");
        subjectF = Theme.field(""); hintF = Theme.field("");
        addTwo(card, g, 7, subjectF, hintF);

        row(card, g, 8, "Difficulty (1=Easy 2=Med 3=Hard):"); row2(card, g, 8, "Marks:");
        diffS  = new JSpinner(new SpinnerNumberModel(1,1,3,1));
        marksS = new JSpinner(new SpinnerNumberModel(2,1,20,1));
        styleSpinner(diffS); styleSpinner(marksS);
        addTwo(card, g, 9, diffS, marksS);

        dynamicPanel = new JPanel();
        dynamicPanel.setOpaque(false);
        g.gridx=0; g.gridy=10; g.gridwidth=2;
        card.add(dynamicPanel, g); g.gridwidth=1;


        g.gridx=0; g.gridy=11; g.gridwidth=2;
        JButton submit = Theme.button("Add Question", Theme.ACCENT2);
        submit.addActionListener(e -> doAddQuestion());
        card.add(submit, g);

        content.add(card, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        add(scroll, BorderLayout.CENTER);

        switchDynamic();
    }

    public void refresh() {
        quizCombo.removeAllItems();
        app.quizService.getAllQuizzes().forEach(q ->
            quizCombo.addItem("[" + q.getQuizId() + "] " + q.getTitle()));
    }

    private void switchDynamic() {
        dynamicPanel.removeAll();
        String type = (String) typeCombo.getSelectedItem();
        if ("MCQ".equals(type)) buildMCQPanel();
        else if ("True/False".equals(type)) buildTFPanel();
        else buildSAPanel();
        dynamicPanel.revalidate(); dynamicPanel.repaint();
    }

    private void buildMCQPanel() {
        dynamicPanel.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,0,4,8); g.fill = GridBagConstraints.HORIZONTAL; g.weightx=1;
        dynamicPanel.add(Theme.label("Options (enter each option):", Theme.FONT_SMALL, Theme.TEXT_SEC), fullG(g,0));
        for (int i = 0; i < 4; i++) {
            optFields[i] = Theme.field("");
            g.gridx=0; g.gridy=i+1; g.gridwidth=1;
            dynamicPanel.add(Theme.label("Option "+(i+1)+":", Theme.FONT_SMALL, Theme.TEXT_SEC), g);
            g.gridx=1; dynamicPanel.add(optFields[i], g);
        }
        dynamicPanel.add(Theme.label("Correct Option (1-4):", Theme.FONT_SMALL, Theme.TEXT_SEC), fullG(g,5));
        correctOptS = new JSpinner(new SpinnerNumberModel(1,1,4,1));
        styleSpinner(correctOptS);
        g.gridx=0; g.gridy=6; g.gridwidth=2; dynamicPanel.add(correctOptS, g);
    }

    private void buildTFPanel() {
        dynamicPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 8));
        dynamicPanel.add(Theme.label("Correct Answer:", Theme.FONT_SMALL, Theme.TEXT_SEC));
        trueRB  = new JRadioButton("True");
        falseRB = new JRadioButton("False");
        trueRB.setFont(Theme.FONT_BODY); trueRB.setForeground(Theme.TEXT_PRI); trueRB.setOpaque(false);
        falseRB.setFont(Theme.FONT_BODY); falseRB.setForeground(Theme.TEXT_PRI); falseRB.setOpaque(false);
        trueRB.setSelected(true);
        ButtonGroup bg = new ButtonGroup(); bg.add(trueRB); bg.add(falseRB);
        dynamicPanel.add(trueRB); dynamicPanel.add(falseRB);
    }

    private void buildSAPanel() {
        dynamicPanel.setLayout(new BorderLayout(0, 6));
        dynamicPanel.add(Theme.label("Accepted Answers (one per line):", Theme.FONT_SMALL, Theme.TEXT_SEC), BorderLayout.NORTH);
        answersArea = new JTextArea(4, 40);
        answersArea.setFont(Theme.FONT_BODY);
        answersArea.setBackground(Theme.BG_INPUT);
        answersArea.setForeground(Theme.TEXT_PRI);
        answersArea.setCaretColor(Theme.ACCENT);
        answersArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(6,10,6,10)));
        dynamicPanel.add(new JScrollPane(answersArea), BorderLayout.CENTER);
    }

    private void doAddQuestion() {
        if (quizCombo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No quizzes available. Create one first."); return;
        }
        String sel  = (String) quizCombo.getSelectedItem();
        int quizId  = Integer.parseInt(sel.substring(1, sel.indexOf(']')));
        String text = questionTextArea.getText().trim();
        String subj = subjectF.getText().trim();
        String hint = hintF.getText().trim();
        if (hint.isEmpty()) hint = "No hint";
        int diff    = (int) diffS.getValue();
        int marks   = (int) marksS.getValue();
        String type = (String) typeCombo.getSelectedItem();

        if (text.isEmpty() || subj.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Question text and subject are required.");
            return;
        }
        try {
            Quiz quiz = app.quizService.getQuiz(quizId);
            switch (type) {
                case "MCQ" -> {
                    List<String> opts = new ArrayList<>();
                    for (JTextField f : optFields) {
                        String v = f.getText().trim();
                        if (!v.isEmpty()) opts.add(v);
                    }
                    if (opts.size() < 2) {
                        JOptionPane.showMessageDialog(this, "Enter at least 2 options."); return;
                    }
                    int corrIdx = (int) correctOptS.getValue() - 1;
                    if (corrIdx >= opts.size()) {
                        JOptionPane.showMessageDialog(this, "Correct option out of range."); return;
                    }
                    app.quizService.addMCQQuestion(quiz, text, subj, diff, marks, hint, opts, corrIdx);
                }
                case "True/False" -> {
                    boolean ans = trueRB.isSelected();
                    app.quizService.addTrueFalseQuestion(quiz, text, subj, diff, marks, hint, ans);
                }
                case "Short Answer" -> {
                    String raw = answersArea.getText().trim();
                    if (raw.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Enter at least one accepted answer."); return;
                    }
                    List<String> answers = Arrays.asList(raw.split("\\n"));
                    app.quizService.addShortAnswerQuestion(quiz, text, subj, diff, marks, hint, answers);
                }
            }
            app.quizService.saveAll();
            JOptionPane.showMessageDialog(this, "Question added to \"" + quiz.getTitle() + "\"!");
            questionTextArea.setText(""); subjectF.setText(""); hintF.setText("");
            if (answersArea != null) answersArea.setText("");
            for (JTextField f : optFields) if (f != null) f.setText("");
        } catch (QuizNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private GridBagConstraints fullG(GridBagConstraints g, int row) {
        g.gridx=0; g.gridy=row; g.gridwidth=2; return g;
    }
    private void row(JPanel p, GridBagConstraints g, int row, String text) {
        g.gridx=0; g.gridy=row; g.gridwidth=1;
        p.add(Theme.label(text, Theme.FONT_SMALL, Theme.TEXT_SEC), g);
    }
    private void row2(JPanel p, GridBagConstraints g, int row, String text) {
        g.gridx=1; g.gridy=row; g.gridwidth=1;
        p.add(Theme.label(text, Theme.FONT_SMALL, Theme.TEXT_SEC), g);
    }
    private void addFull(JPanel p, GridBagConstraints g, int row, Component c) {
        g.gridx=0; g.gridy=row; g.gridwidth=2; p.add(c, g); g.gridwidth=1;
    }
    private void addTwo(JPanel p, GridBagConstraints g, int row, Component c1, Component c2) {
        g.gridx=0; g.gridy=row; p.add(c1, g); g.gridx=1; p.add(c2, g);
    }
    private void styleSpinner(JSpinner s) {
        s.setFont(Theme.FONT_BODY);
        s.setBackground(Theme.BG_INPUT);
        s.setForeground(Theme.TEXT_PRI);
    }
}
