import java.util.*;


class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String message) {
        super(message);
    }
}


abstract class Person {
    protected String name;
    protected String email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public abstract void displayInfo();
}


class Student extends Person {
    private int rollNo;
    private String course;
    private double marks;
    private char grade;

    
    public Student(int rollNo, String name, String email, String course, double marks) {
        super(name, email);

        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty() || course == null || course.trim().isEmpty()) {
            throw new IllegalArgumentException("Fields cannot be empty!");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Invalid marks! Should be between 0 and 100");
        }

        this.rollNo = rollNo;
        this.course = course;
        this.marks = marks;
        calculateGrade();
    }

    // Method overriding (runtime polymorphism)
    @Override
    public void displayInfo() {
        System.out.println("Student Info:");
        System.out.println("Roll No: " + rollNo);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Course: " + course);
        System.out.println("Marks: " + marks);
        System.out.println("Grade: " + grade);
        System.out.println("----------------------");
    }

    // Method overloading (compile-time polymorphism)
    public void displayInfo(String note) {
        displayInfo();
        System.out.println("Note: " + note);
    }

    // Grade calculation
    private void calculateGrade() {
        if (marks >= 90) grade = 'A';
        else if (marks >= 75) grade = 'B';
        else if (marks >= 60) grade = 'C';
        else grade = 'D';
    }

    public int getRollNo() { return rollNo; }
    public void setMarks(double marks) {
        this.marks = marks;
        calculateGrade();
    }
}


interface RecordActions {
    void addStudent(Student student);
    void deleteStudent(int rollNo) throws StudentNotFoundException;
    void updateStudent(int rollNo, double newMarks) throws StudentNotFoundException;
    void viewStudents();
}


class StudentManager implements RecordActions {
    private Map<Integer, Student> studentDB = new HashMap<>();

    // Adding student with loading simulation using multithreading
    @Override
    public synchronized void addStudent(Student student) {
        if (studentDB.containsKey(student.getRollNo())) {
            System.out.println("❌ Error: Duplicate Roll Number!");
            return;
        }

        Thread loader = new Thread(() -> {
            System.out.print("Adding student");
            try {
                for (int i = 0; i < 5; i++) {
                    Thread.sleep(300);
                    System.out.print(".");
                }
            } catch (InterruptedException ignored) {}
            System.out.println("\n✔ Student added successfully!");
            studentDB.put(student.getRollNo(), student);
        });

        loader.start();

        try {
            loader.join();
        } catch (InterruptedException ignored) {}
    }

    @Override
    public void deleteStudent(int rollNo) throws StudentNotFoundException {
        if (studentDB.remove(rollNo) == null) {
            throw new StudentNotFoundException("Student with Roll No " + rollNo + " not found.");
        }
        System.out.println("✔ Student deleted successfully.");
    }

    @Override
    public void updateStudent(int rollNo, double newMarks) throws StudentNotFoundException {
        Student student = studentDB.get(rollNo);
        if (student == null) {
            throw new StudentNotFoundException("Student with Roll No " + rollNo + " not found.");
        }
        student.setMarks(newMarks);
        System.out.println("✔ Marks updated successfully.");
    }

    @Override
    public void viewStudents() {
        if (studentDB.isEmpty()) {
            System.out.println("ℹ No student records available.");
            return;
        }
        for (Student s : studentDB.values()) {
            s.displayInfo();
        }
    }
}


public class Main {
    public static void main(String[] args) {
        StudentManager manager = new StudentManager();

        try {
            // Using Wrapper classes (Integer, Double) + autoboxing
            Integer roll1 = 101;
            Double marks1 = 88.5;

            // Creating student with valid data
            Student s1 = new Student(roll1, "Ankit", "ankit@mail.com", "B.Tech", marks1);
            manager.addStudent(s1);

            // Another student
            Integer roll2 = 102;
            Double marks2 = 92.0;
            Student s2 = new Student(roll2, "Riya", "riya@mail.com", "M.Tech", marks2);
            manager.addStudent(s2);

            // Wait for loading threads to complete
            Thread.sleep(2100);

            // Viewing students
            manager.viewStudents();

            // Exception example (invalid student update)
            try {
                manager.updateStudent(103, 80);
            } catch (StudentNotFoundException ex) {
                System.out.println("❌ " + ex.getMessage());
            }

            // Valid update
            manager.updateStudent(101, 95);
            manager.viewStudents();

        } catch (IllegalArgumentException ex) {
            System.out.println("❌ Input Error: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("❌ Unexpected Error: " + ex.getMessage());
        } finally {
            System.out.println("\n🛑 Program Finished.");
        }
    }
}
