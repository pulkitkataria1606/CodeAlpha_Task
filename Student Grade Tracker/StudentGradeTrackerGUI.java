import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

class Student {
    private String name;
    private ArrayList<Integer> grades;

    public Student(String name) {
        this.name = name;
        this.grades = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void addGrade(int grade) {
        grades.add(grade);
    }

    public ArrayList<Integer> getGrades() {
        return grades;
    }

    public double getAverage() {
        if (grades.isEmpty()) return 0;
        double sum = 0;
        for (int g : grades) sum += g;
        return sum / grades.size();
    }

    public int getHighest() {
        if (grades.isEmpty()) return 0;
        int max = grades.get(0);
        for (int g : grades) if (g > max) max = g;
        return max;
    }

    public int getLowest() {
        if (grades.isEmpty()) return 0;
        int min = grades.get(0);
        for (int g : grades) if (g < min) min = g;
        return min;
    }
}

public class StudentGradeTrackerGUI extends JFrame {
    private JTextField nameField, gradeField;
    private JTextArea outputArea;
    private ArrayList<Student> students;
    private Student currentStudent;

    public StudentGradeTrackerGUI() {
        students = new ArrayList<>();

        setTitle("Student Grade Tracker");
        setSize(500, 400);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Top panel for student info
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));

        inputPanel.add(new JLabel("Student Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Grade:"));
        gradeField = new JTextField();
        inputPanel.add(gradeField);

        JButton addStudentBtn = new JButton("Add Student");
        JButton addGradeBtn = new JButton("Add Grade");

        inputPanel.add(addStudentBtn);
        inputPanel.add(addGradeBtn);

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);

        // Bottom panel for report button
        JPanel bottomPanel = new JPanel();
        JButton showReportBtn = new JButton("Show Summary Report");
        bottomPanel.add(showReportBtn);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        addStudentBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (!name.isEmpty()) {
                currentStudent = new Student(name);
                students.add(currentStudent);
                outputArea.append("Added student: " + name + "\n");
                nameField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Please enter a student name.");
            }
        });

        addGradeBtn.addActionListener(e -> {
            if (currentStudent == null) {
                JOptionPane.showMessageDialog(this, "Please add a student first.");
                return;
            }
            try {
                int grade = Integer.parseInt(gradeField.getText().trim());
                currentStudent.addGrade(grade);
                outputArea.append("Added grade: " + grade + " for " + currentStudent.getName() + "\n");
                gradeField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for the grade.");
            }
        });

        showReportBtn.addActionListener(e -> {
            outputArea.append("\n==== Summary Report ====\n");
            for (Student s : students) {
                outputArea.append("Name: " + s.getName() + "\n");
                outputArea.append("Grades: " + s.getGrades() + "\n");
                outputArea.append(String.format("Average: %.2f\n", s.getAverage()));
                outputArea.append("Highest: " + s.getHighest() + "\n");
                outputArea.append("Lowest: " + s.getLowest() + "\n");
                outputArea.append("--------------------------\n");
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentGradeTrackerGUI tracker = new StudentGradeTrackerGUI();
            tracker.setVisible(true);
        });
    }
}
