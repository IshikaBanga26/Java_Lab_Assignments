import java.util.*;

// ========== ABSTRACT CLASS ==========
abstract class Person {
    protected String name;
    protected String email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public abstract void displayInfo();
}

// ========== STUDENT CLASS ==========
class Student extends Person {
    private int rollNo;
    private String course;
    private double marks;
    private String grade;

    public Student(int rollNo, String name, String email, String course, double marks, String grade) {
        super(name, email);
        this.rollNo = rollNo;
        this.course = course;
        this.marks = marks;
        this.grade = grade;
    }

    // Method Overriding
    @Override
    public void displayInfo() {
        System.out.println("Student Info:");
        System.out.println("Roll No: " + rollNo);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Course: " + course);
    }

    // Method Overloading
    public void displayInfo(boolean showGrade) {
        displayInfo();
        if (showGrade) {
            System.out.println("Marks: " + marks);
            System.out.println("Grade: " + grade);
        }
    }

    public int getRollNo() {
        return rollNo;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    @Override
    protected void finalize() throws Throwable {
        System.out.println("Finalize method called before object is garbage collected.");
    }
}

// ========== INTERFACE ==========
interface RecordActions {
    void addStudent();
    void deleteStudent(int rollNo);
    void updateStudent(int rollNo);
    void searchStudent(int rollNo);
    void viewAllStudents();
}

// ========== FINAL CLASS ==========
final class SystemMessage {
    public final void showFinalMessage() {
        System.out.println("This is a final method in a final class.");
    }
}

// ========== STUDENT MANAGER ==========
class StudentManager implements RecordActions {

    private Map<Integer, Student> studentMap = new HashMap<>();

    @Override
    public void addStudent() {
        Student s1 = new Student(101, "Ankit", "ankit@mail.com", "B.Tech", 85.5, "A");
        Student s2 = new Student(102, "Riya", "riya@mail.com", "M.Tech", 90.0, "A+");

        // Prevent duplicate roll numbers
        if (!studentMap.containsKey(s1.getRollNo())) {
            studentMap.put(s1.getRollNo(), s1);
        }
        if (!studentMap.containsKey(s2.getRollNo())) {
            studentMap.put(s2.getRollNo(), s2);
        }
    }

    @Override
    public void deleteStudent(int rollNo) {
        studentMap.remove(rollNo);
    }

    @Override
    public void updateStudent(int rollNo) {
        if (studentMap.containsKey(rollNo)) {
            studentMap.get(rollNo).setCourse("Updated Course");
        }
    }

    @Override
    public void searchStudent(int rollNo) {
        if (studentMap.containsKey(rollNo)) {
            studentMap.get(rollNo).displayInfo();
        } else {
            System.out.println("Student not found");
        }
    }

    @Override
    public void viewAllStudents() {
        for (Student s : studentMap.values()) {
            s.displayInfo();
            System.out.println();
        }
    }

    // Method Overloading
    public void searchStudent(String name) {
        for (Student s : studentMap.values()) {
            if (s.toString().contains(name)) {
                s.displayInfo();
            }
        }
    }

    public Map<Integer, Student> getStudentMap() {
        return studentMap;
    }
}

// ========== MAIN CLASS ==========
public class Main {
    public static void main(String[] args) {

        StudentManager manager = new StudentManager();

        // Add & Display
        manager.addStudent();
        manager.viewAllStudents();

        // Overloaded display method
        Student s = manager.getStudentMap().get(101);
        if (s != null) {
            System.out.println("[Note] Overloaded display method:");
            s.displayInfo(true);
        }

        // Final class & method
        SystemMessage msg = new SystemMessage();
        msg.showFinalMessage();

        // Finalize demo
        s = null;
        System.gc();
    }
}
