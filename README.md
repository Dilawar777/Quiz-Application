Java Quiz Application

A Java Swing desktop application that allows an admin to create and manage quizzes, and students to take them, view results, and compete on a leaderboard. The project demonstrates core Object-Oriented Programming principles including inheritance, polymorphism, encapsulation, abstraction, and exception handling. 

Full Name CMS/Student ID   Section

Dilawar   023-25-0028     D

Project Purpose

The Quiz Application is a role-based desktop tool built for educational settings. An Admin can create quizzes with three types of questions (Multiple Choice, True/False, and Short Answer), manage users, and view all student results. A Student can log in, take available quizzes within a time limit, view their personal results, and check the leaderboard rankings.


Main Modules
1. Model Layer — src/quiz/model/
   ClassDescriptionUserAbstract base for all users (encapsulation, abstraction)AdminExtends User; has quiz/user management privilegesStudentExtends User; tracks roll number, program, and semesterQuestionAbstract base for all question types; implements Gradable interfaceMCQQuestionMultiple-choice question with 4 options (inherits Question)TrueFalseQuestionTrue/False question (inherits Question)ShortAnswerQuestionOpen-text question with keyword-based grading (inherits Question)QuizHolds a polymorphic list of Question objects; computes total marks and pass markQuizResultRecords a student's score, answers, and timestamp for one quiz attemptGradableInterface defining checkAnswer(), getMarks(), and getHint()

2. Service Layer — src/quiz/service/
   ClassDescriptionQuizServiceCreates/manages quizzes and questions, grades attempts, computes leaderboardUserServiceHandles registration, login (SHA-256 hashed passwords), and user CRUD
3. Persistence — src/quiz/util/
   ClassDescriptionFileManagerSerialises User, Quiz, and QuizResult lists to .dat binary files; writes an audit activity.log; provides SHA-256 password hashing
4. Exception Layer — src/quiz/exception/
   Custom checked/unchecked exceptions: UserNotFoundException, DuplicateUserException, InvalidInputException, QuizNotFoundException.
5. UI Layer — src/quiz/ui/
   Built with Java Swing (Nimbus Look & Feel).
   Class / PanelDescriptionQuizAppFrameMain JFrame; switches between panels via CardLayoutThemeCentral colour palette and font constantsNavBarTop navigation bar with role-aware buttonsLoginPanelUsername/password login screenRegisterPanelNew student registration formStudentDashboardLists available quizzes for the logged-in studentAdminDashboardAdmin home with stats summaryQuizTakingPanelTimed quiz interface with per-question navigation and hint displayResultPanelShows score, pass/fail, and per-question breakdown after a quizMyResultsPanelStudent's full attempt historyAllResultsPanelAdmin view of every student's resultsLeaderboardPanelRanked top-10 student scoresAddQuestionPanelAdmin form to add MCQ, True/False, or Short-Answer questionsAdminQuizMgrAdmin quiz list with activate/deactivate controlsUserMgrPanelAdmin panel for viewing and deleting student accounts

How to Run
Prerequisites

Java 17 or higher (JDK)
No external libraries required (pure Java SE + Swing)

Option A — Run the pre-built JAR
bashjava -jar QuizProject.jar
Option B — Compile from source
bash# From the project root (QuizProject/)
javac -d out -sourcepath src src/quiz/Main.java
java -cp out quiz.Main
Default Credentials
RoleUsernamePasswordAdminadminadmin123Studentstudent1pass123

Data files (users.dat, quizzes.dat, results.dat, activity.log) are created automatically in a data/ folder on first run.

Demo Video
https://youtu.be/JqOZeOZwY0c?si=fef4-6HM30EShlL4

GitHub Repository
https://github.com/Dilawar777/Quiz-Application.git