import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Online Examination System (Java Swing)
 * Screens: Login -> Profile Update -> Exam (timer + MCQs) -> Result -> Logout
 */
public class OnlineExamSystem extends JFrame {

    // ====== CONFIG: change to 1 to quickly test the auto-submit ======
    private static final int EXAM_MINUTES = 30;

    // ====== Simple data classes ======
    static class User {
        String password;
        String displayName;
        User(String password, String displayName) {
            this.password = password;
            this.displayName = displayName;
        }
    }

    static class Question {
        String text;
        String[] options;
        int correct; // index 0-3
        Question(String text, String[] options, int correct) {
            this.text = text;
            this.options = options;
            this.correct = correct;
        }
    }

    // ====== Data ======
    private final Map<String, User> users = new HashMap<>();
    private final List<Question> questions = new ArrayList<>();

    // ====== Layout ======
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    // Login widgets
    private final JTextField userField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);

    // Profile widgets
    private final JLabel welcomeLabel = new JLabel();
    private final JTextField nameField = new JTextField(15);
    private final JPasswordField newPassField = new JPasswordField(15);
    private final JPasswordField confirmPassField = new JPasswordField(15);

    // Exam widgets
    private final JLabel counterLabel = new JLabel();
    private final JLabel timerLabel = new JLabel();
    private final JTextArea questionArea = new JTextArea();
    private final JRadioButton[] radios = new JRadioButton[4];
    private final ButtonGroup group = new ButtonGroup();
    private final JButton prevBtn = new JButton("< Previous");
    private final JButton nextBtn = new JButton("Next >");

    // Result container
    private final JPanel resultPanel = new JPanel(new BorderLayout(10, 10));

    // ====== Session state ======
    private User currentUser;
    private String currentUsername;
    private int currentIndex;
    private int[] answers;
    private int remainingSeconds;
    private long startMillis;
    private boolean examRunning = false;
    private javax.swing.Timer timer;

    public OnlineExamSystem() {
        super("Online Examination System");
        loadUsers();
        loadQuestions();

        root.add(buildLoginPanel(), "login");
        root.add(buildProfilePanel(), "profile");
        root.add(buildExamPanel(), "exam");
        root.add(resultPanel, "result");
        add(root);

        // Session management: ask before closing during an exam
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (examRunning) {
                    int choice = JOptionPane.showConfirmDialog(OnlineExamSystem.this,
                            "Are you sure you want to quit?\nYour exam progress will be lost.",
                            "Quit Exam", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (choice != JOptionPane.YES_OPTION) return;
                    if (timer != null) timer.stop();
                }
                dispose();
                System.exit(0);
            }
        });

        setSize(900, 600);
        setLocationRelativeTo(null);
        cards.show(root, "login");
    }

    // ================= DATA =================
    private void loadUsers() {
        users.put("student", new User("1234", "Student One"));
        users.put("shubh", new User("abcd", "Shubh"));
    }

    private void loadQuestions() {
        questions.add(new Question("Which keyword is used to inherit a class in Java?",
                new String[]{"extends", "implements", "inherits", "super"}, 0));
        questions.add(new Question("What is the default value of an int instance variable?",
                new String[]{"0", "null", "undefined", "-1"}, 0));
        questions.add(new Question("Which collection does NOT allow duplicate elements?",
                new String[]{"ArrayList", "LinkedList", "HashSet", "Vector"}, 2));
        questions.add(new Question("Which is the correct signature of the main method?",
                new String[]{"public static void main(String[] args)", "public void main(String[] args)",
                        "static void main()", "public static int main(String[] args)"}, 0));
        questions.add(new Question("Which of these is NOT a primitive data type?",
                new String[]{"int", "boolean", "String", "char"}, 2));
        questions.add(new Question("What is the size of an int in Java?",
                new String[]{"8 bits", "16 bits", "32 bits", "64 bits"}, 2));
        questions.add(new Question("Which keyword prevents a method from being overridden?",
                new String[]{"static", "final", "abstract", "const"}, 1));
        questions.add(new Question("In which package is the Scanner class present?",
                new String[]{"java.io", "java.util", "java.lang", "java.net"}, 1));
        questions.add(new Question("What does JVM stand for?",
                new String[]{"Java Variable Machine", "Java Virtual Machine",
                        "Java Verified Module", "Joint Virtual Machine"}, 1));
        questions.add(new Question("Which loop is guaranteed to execute at least once?",
                new String[]{"for", "while", "do-while", "for-each"}, 2));
    }

    // ================= LOGIN SCREEN =================
    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Online Examination System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        p.add(title, c);

        c.gridwidth = 1;
        c.gridy = 1; c.gridx = 0; p.add(new JLabel("Username:"), c);
        c.gridx = 1; p.add(userField, c);

        c.gridy = 2; c.gridx = 0; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(passField, c);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("New User? Register");
        JPanel loginBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        loginBtns.add(loginBtn);
        loginBtns.add(registerBtn);
        c.gridy = 3; c.gridx = 0; c.gridwidth = 2;
        p.add(loginBtns, c);

        JLabel hint = new JLabel("New here? Click Register.  Demo login: student / 1234", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        c.gridy = 4;
        p.add(hint, c);

        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> doRegister());
        passField.addActionListener(e -> doLogin()); // Enter key
        return p;
    }

    private void doLogin() {
        String u = userField.getText().trim();
        String pw = new String(passField.getPassword());

        if (u.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.",
                    "Missing Details", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = users.get(u);
        if (user == null || !user.password.equals(pw)) {
            JOptionPane.showMessageDialog(this, "Access denied: invalid username or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            passField.setText("");
            return;
        }
        currentUsername = u;
        currentUser = user;
        prepareProfile();
        cards.show(root, "profile");
    }

    // ================= REGISTRATION =================
    private void doRegister() {
        JTextField regUser = new JTextField(15);
        JTextField regName = new JTextField(15);
        JPasswordField regPass = new JPasswordField(15);
        JPasswordField regConfirm = new JPasswordField(15);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Choose Username:"));  form.add(regUser);
        form.add(new JLabel("Display Name:"));     form.add(regName);
        form.add(new JLabel("Choose Password:"));  form.add(regPass);
        form.add(new JLabel("Confirm Password:")); form.add(regConfirm);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, form, "New User Registration",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return; // cancelled

            String u = regUser.getText().trim();
            String name = regName.getText().trim();
            String pw = new String(regPass.getPassword());
            String confirm = new String(regConfirm.getPassword());

            String error = null;
            if (u.isEmpty() || name.isEmpty() || pw.isEmpty()) {
                error = "All fields are required.";
            } else if (u.contains(" ")) {
                error = "Username cannot contain spaces.";
            } else if (users.containsKey(u)) {
                error = "This username is already taken. Please choose another.";
            } else if (pw.length() < 4) {
                error = "Password must be at least 4 characters.";
            } else if (!pw.equals(confirm)) {
                error = "Passwords do not match.";
            }

            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Registration Error",
                        JOptionPane.WARNING_MESSAGE);
                continue; // show the form again
            }

            users.put(u, new User(pw, name));
            userField.setText(u);
            passField.setText("");
            JOptionPane.showMessageDialog(this,
                    "Registration successful!\n\nYour username: " + u
                            + "\nUse the password you just set to log in.",
                    "Registered", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }

    // ================= PROFILE SCREEN =================
    private JPanel buildProfilePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        p.add(welcomeLabel, c);

        JLabel info = new JLabel("Update your profile (optional) before starting the exam.");
        c.gridy = 1;
        p.add(info, c);

        c.gridwidth = 1;
        c.gridy = 2; c.gridx = 0; p.add(new JLabel("Display Name:"), c);
        c.gridx = 1; p.add(nameField, c);

        c.gridy = 3; c.gridx = 0; p.add(new JLabel("New Password:"), c);
        c.gridx = 1; p.add(newPassField, c);

        c.gridy = 4; c.gridx = 0; p.add(new JLabel("Confirm Password:"), c);
        c.gridx = 1; p.add(confirmPassField, c);

        JLabel note = new JLabel("(Leave password blank to keep the current one)");
        note.setForeground(Color.GRAY);
        c.gridy = 5; c.gridx = 0; c.gridwidth = 2;
        p.add(note, c);

        JButton saveBtn = new JButton("Save Changes");
        JButton startBtn = new JButton("Start Exam");
        JButton backBtn = new JButton("Back to Login");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btns.add(saveBtn);
        btns.add(startBtn);
        btns.add(backBtn);
        c.gridy = 6;
        p.add(btns, c);

        JLabel rules = new JLabel("<html><center>Exam: " + questions.size() + " questions, "
                + EXAM_MINUTES + " minutes. It auto-submits when time runs out.</center></html>",
                SwingConstants.CENTER);
        c.gridy = 7;
        p.add(rules, c);

        saveBtn.addActionListener(e -> saveProfile());
        startBtn.addActionListener(e -> startExam());
        backBtn.addActionListener(e -> logout());
        return p;
    }

    private void prepareProfile() {
        welcomeLabel.setText("Welcome, " + currentUser.displayName + "!");
        nameField.setText(currentUser.displayName);
        newPassField.setText("");
        confirmPassField.setText("");
    }

    private void saveProfile() {
        String newName = nameField.getText().trim();
        String np = new String(newPassField.getPassword());
        String cp = new String(confirmPassField.getPassword());

        if (newName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Display name cannot be empty.",
                    "Invalid Name", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!np.isEmpty()) {
            if (np.length() < 4) {
                JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.",
                        "Weak Password", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!np.equals(cp)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.",
                        "Mismatch", JOptionPane.WARNING_MESSAGE);
                return;
            }
            currentUser.password = np;
        }
        currentUser.displayName = newName;
        welcomeLabel.setText("Welcome, " + currentUser.displayName + "!");
        newPassField.setText("");
        confirmPassField.setText("");
        JOptionPane.showMessageDialog(this, "Profile updated successfully.",
                "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= EXAM SCREEN =================
    private JPanel buildExamPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Top bar: question counter + timer
        counterLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        JPanel top = new JPanel(new BorderLayout());
        top.add(counterLabel, BorderLayout.WEST);
        top.add(timerLabel, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        // Centre: question + 4 radio buttons
        questionArea.setEditable(false);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setFont(new Font("SansSerif", Font.BOLD, 20));
        questionArea.setOpaque(false);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        for (int i = 0; i < 4; i++) {
            radios[i] = new JRadioButton();
            radios[i].setFont(new Font("SansSerif", Font.PLAIN, 17));
            group.add(radios[i]);
            optionsPanel.add(radios[i]);
        }
        JPanel center = new JPanel(new BorderLayout(10, 20));
        center.add(questionArea, BorderLayout.NORTH);
        center.add(optionsPanel, BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);

        // Bottom: navigation + submit
        JButton clearBtn = new JButton("Clear Answer");
        JButton submitBtn = new JButton("Submit Exam");
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        navPanel.add(prevBtn);
        navPanel.add(nextBtn);
        navPanel.add(clearBtn);
        bottom.add(navPanel, BorderLayout.WEST);
        bottom.add(submitBtn, BorderLayout.EAST);
        p.add(bottom, BorderLayout.SOUTH);

        prevBtn.addActionListener(e -> navigate(-1));
        nextBtn.addActionListener(e -> navigate(1));
        clearBtn.addActionListener(e -> {
            group.clearSelection();
            answers[currentIndex] = -1;
        });
        submitBtn.addActionListener(e -> manualSubmit());
        return p;
    }

    private void startExam() {
        answers = new int[questions.size()];
        java.util.Arrays.fill(answers, -1);
        currentIndex = 0;
        remainingSeconds = EXAM_MINUTES * 60;
        startMillis = System.currentTimeMillis();
        examRunning = true;

        cards.show(root, "exam");
        showQuestion();
        updateTimerLabel();

        timer = new javax.swing.Timer(1000, e -> tick());
        timer.start();
    }

    private void tick() {
        remainingSeconds--;
        updateTimerLabel();
        if (remainingSeconds <= 0) {
            finishExam(true);
        }
    }

    private void updateTimerLabel() {
        int m = Math.max(remainingSeconds, 0) / 60;
        int s = Math.max(remainingSeconds, 0) % 60;
        timerLabel.setText(String.format("Time Left: %02d:%02d", m, s));
        timerLabel.setForeground(remainingSeconds <= 60 ? Color.RED : Color.BLACK);
    }

    private void saveCurrentAnswer() {
        for (int i = 0; i < 4; i++) {
            if (radios[i].isSelected()) {
                answers[currentIndex] = i;
                return;
            }
        }
    }

    private void navigate(int delta) {
        saveCurrentAnswer();
        currentIndex += delta;
        showQuestion();
    }

    private void showQuestion() {
        Question q = questions.get(currentIndex);
        counterLabel.setText("Question " + (currentIndex + 1) + " of " + questions.size());
        questionArea.setText(q.text);
        group.clearSelection();
        for (int i = 0; i < 4; i++) {
            radios[i].setText(q.options[i]);
        }
        if (answers[currentIndex] >= 0) {
            radios[answers[currentIndex]].setSelected(true);
        }
        prevBtn.setEnabled(currentIndex > 0);
        nextBtn.setEnabled(currentIndex < questions.size() - 1);
    }

    private void manualSubmit() {
        saveCurrentAnswer();
        int unanswered = 0;
        for (int a : answers) if (a == -1) unanswered++;

        String msg = "Are you sure you want to submit the exam?";
        if (unanswered > 0) msg += "\nYou have " + unanswered + " unanswered question(s).";

        int choice = JOptionPane.showConfirmDialog(this, msg, "Submit Exam",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            finishExam(false);
        }
    }

    private void finishExam(boolean auto) {
        if (timer != null) timer.stop();
        saveCurrentAnswer();
        examRunning = false;

        long takenSeconds = auto ? EXAM_MINUTES * 60L
                : (System.currentTimeMillis() - startMillis) / 1000;
        if (takenSeconds > EXAM_MINUTES * 60L) takenSeconds = EXAM_MINUTES * 60L;

        buildResultPanel(takenSeconds);
        cards.show(root, "result");

        if (auto) {
            JOptionPane.showMessageDialog(this, "Time is up! Your exam has been auto-submitted.",
                    "Time Over", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ================= RESULT SCREEN =================
    private void buildResultPanel(long takenSeconds) {
        int correct = 0, incorrect = 0, unanswered = 0;
        String[] cols = {"Q.No", "Question", "Your Answer", "Correct Answer", "Result"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String yours = answers[i] == -1 ? "-" : q.options[answers[i]];
            String result;
            if (answers[i] == -1) {
                unanswered++;
                result = "Unanswered";
            } else if (answers[i] == q.correct) {
                correct++;
                result = "Correct";
            } else {
                incorrect++;
                result = "Incorrect";
            }
            model.addRow(new Object[]{i + 1, q.text, yours, q.options[q.correct], result});
        }

        int total = questions.size();
        int percent = (int) Math.round(correct * 100.0 / total);

        JLabel scoreLabel = new JLabel("Score: " + correct + " out of " + total + " (" + percent + "%)",
                SwingConstants.CENTER);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel timeLabel = new JLabel("Time taken: " + (takenSeconds / 60) + " min "
                + (takenSeconds % 60) + " sec", SwingConstants.CENTER);
        timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 17));

        JLabel summaryLabel = new JLabel("Correct: " + correct + "   |   Incorrect: " + incorrect
                + "   |   Unanswered: " + unanswered, SwingConstants.CENTER);
        summaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 17));

        JPanel top = new JPanel(new GridLayout(4, 1, 0, 4));
        JLabel nameLabel = new JLabel("Candidate: " + currentUser.displayName
                + " (" + currentUsername + ")", SwingConstants.CENTER);
        top.add(nameLabel);
        top.add(scoreLabel);
        top.add(timeLabel);
        top.add(summaryLabel);

        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(170);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                Component comp = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
                String v = String.valueOf(value);
                if (!sel) {
                    comp.setForeground(v.equals("Correct") ? new Color(0, 130, 0)
                            : v.equals("Incorrect") ? Color.RED : Color.DARK_GRAY);
                }
                return comp;
            }
        });

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.add(logoutBtn);

        resultPanel.removeAll();
        resultPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        resultPanel.add(top, BorderLayout.NORTH);
        resultPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        resultPanel.add(bottom, BorderLayout.SOUTH);
        resultPanel.revalidate();
        resultPanel.repaint();
    }

    // ================= LOGOUT =================
    private void logout() {
        if (timer != null) timer.stop();
        examRunning = false;
        currentUser = null;
        currentUsername = null;
        userField.setText("");
        passField.setText("");
        cards.show(root, "login");
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OnlineExamSystem().setVisible(true));
    }
}