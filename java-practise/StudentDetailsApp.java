import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class StudentDetailsApp extends JFrame {
    private static final Path DATA_FILE = Path.of("data", "students.tsv");

    private final Map<String, Student> students = new LinkedHashMap<>();

    private final JTextField nameField = new JTextField(20);
    private final JTextField rollNoField = new JTextField(20);
    private final JTextField physicsField = new JTextField(20);
    private final JTextField chemistryField = new JTextField(20);
    private final JTextField mathsField = new JTextField(20);
    private final JTextField resultField = new JTextField(20);

    public StudentDetailsApp() {
        super("Students Details");
        loadStudents();
        buildUi();
    }

    private void buildUi() {
        JLabel heading = new JLabel("STUDENTS DETAILS", JLabel.CENTER);
        heading.setFont(new Font("Times New Roman", Font.BOLD, 22));

        JPanel form = new JPanel(new FlowLayout());
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("RollNo"));
        form.add(rollNoField);
        form.add(new JLabel("Physics"));
        form.add(physicsField);
        form.add(new JLabel("Chemistry"));
        form.add(chemistryField);
        form.add(new JLabel("Maths"));
        form.add(mathsField);
        form.add(new JLabel("Result"));
        form.add(resultField);

        JButton updateButton = new JButton("Update");
        JButton insertButton = new JButton("Insert");
        JButton deleteButton = new JButton("Delete");
        JButton selectButton = new JButton("Select");

        updateButton.addActionListener(event -> updateStudent());
        insertButton.addActionListener(event -> insertStudent());
        deleteButton.addActionListener(event -> deleteStudent());
        selectButton.addActionListener(event -> selectStudent());

        form.add(updateButton);
        form.add(insertButton);
        form.add(deleteButton);
        form.add(selectButton);

        resultField.setEditable(false);

        add(heading, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        setSize(600, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void insertStudent() {
        Student student = readStudentFromFields();
        if (student == null) {
            return;
        }
        if (students.containsKey(student.rollNo())) {
            showMessage("A student with this roll number already exists.");
            return;
        }
        students.put(student.rollNo(), student);
        saveStudents();
        calculateResult(student);
        showMessage("Student inserted.");
    }

    private void updateStudent() {
        Student student = readStudentFromFields();
        if (student == null) {
            return;
        }
        if (!students.containsKey(student.rollNo())) {
            showMessage("No student found with this roll number.");
            return;
        }
        students.put(student.rollNo(), student);
        saveStudents();
        calculateResult(student);
        showMessage("Student updated.");
    }

    private void deleteStudent() {
        String rollNo = rollNoField.getText().trim();
        if (rollNo.isEmpty()) {
            showMessage("Enter a roll number first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete record with roll number " + rollNo + "?",
                "Confirm delete",
                JOptionPane.OK_CANCEL_OPTION
        );
        if (choice == JOptionPane.OK_OPTION && students.remove(rollNo) != null) {
            saveStudents();
            clearFields();
            showMessage("Student deleted.");
        } else if (choice == JOptionPane.OK_OPTION) {
            showMessage("No student found with this roll number.");
        }
    }

    private void selectStudent() {
        String rollNo = rollNoField.getText().trim();
        if (rollNo.isEmpty()) {
            showMessage("Enter a roll number first.");
            return;
        }
        Student student = students.get(rollNo);
        if (student == null) {
            showMessage("No student found with this roll number.");
            return;
        }
        writeStudentToFields(student);
        calculateResult(student);
    }

    private Student readStudentFromFields() {
        String name = nameField.getText().trim();
        String rollNo = rollNoField.getText().trim();
        if (name.isEmpty() || rollNo.isEmpty()) {
            showMessage("Name and roll number are required.");
            return null;
        }

        try {
            int physics = parseMark(physicsField.getText(), "Physics");
            int chemistry = parseMark(chemistryField.getText(), "Chemistry");
            int maths = parseMark(mathsField.getText(), "Maths");
            return new Student(name, rollNo, physics, chemistry, maths);
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage());
            return null;
        }
    }

    private int parseMark(String value, String subject) {
        try {
            int mark = Integer.parseInt(value.trim());
            if (mark < 0 || mark > 100) {
                throw new IllegalArgumentException(subject + " marks must be between 0 and 100.");
            }
            return mark;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(subject + " marks must be a number.");
        }
    }

    private void writeStudentToFields(Student student) {
        nameField.setText(student.name());
        rollNoField.setText(student.rollNo());
        physicsField.setText(String.valueOf(student.physics()));
        chemistryField.setText(String.valueOf(student.chemistry()));
        mathsField.setText(String.valueOf(student.maths()));
    }

    private void calculateResult(Student student) {
        if (student.physics() > 40 && student.chemistry() > 40 && student.maths() > 40) {
            resultField.setText("PASS");
        } else {
            resultField.setText("FAIL");
        }
    }

    private void clearFields() {
        nameField.setText("");
        rollNoField.setText("");
        physicsField.setText("");
        chemistryField.setText("");
        mathsField.setText("");
        resultField.setText("");
    }

    private void loadStudents() {
        if (!Files.exists(DATA_FILE)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                String[] parts = line.split("\t", -1);
                if (parts.length == 5) {
                    Student student = new Student(
                            parts[0],
                            parts[1],
                            Integer.parseInt(parts[2]),
                            Integer.parseInt(parts[3]),
                            Integer.parseInt(parts[4])
                    );
                    students.put(student.rollNo(), student);
                }
            }
        } catch (IOException | NumberFormatException ex) {
            showMessage("Could not load saved students: " + ex.getMessage());
        }
    }

    private void saveStudents() {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            StringBuilder content = new StringBuilder();
            for (Student student : students.values()) {
                content.append(student.name()).append('\t')
                        .append(student.rollNo()).append('\t')
                        .append(student.physics()).append('\t')
                        .append(student.chemistry()).append('\t')
                        .append(student.maths()).append('\n');
            }
            Files.writeString(DATA_FILE, content.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            showMessage("Could not save students: " + ex.getMessage());
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentDetailsApp().setVisible(true));
    }

    private record Student(String name, String rollNo, int physics, int chemistry, int maths) {
    }
}
