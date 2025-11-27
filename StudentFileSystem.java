import java.io.*;
import java.util.*;

// ================= Custom Exceptions =================
class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String msg) {
        super(msg);
    }
}

class InvalidInputException extends Exception {
    public InvalidInputException(String msg) {
        super(msg);
    }
}

// ================= Abstract Person =================
abstract class Person {
    protected String name;
    protected String email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public abstract void displayInfo();
}

// ================= Student Class =================
final class Student extends Person {
    private Integer rollNo;     // wrapper class
    private String course;
    private Double marks;       // wrapper class
    private String grade;

    public Student(Integer rollNo, String name, String email, String course, Double marks) {
        super(name, email);
        this.rollNo = rollNo;
        this.course = course;
        this.marks = marks;
        this.grade = calculateGrade();
    }

    public Integer getRollNo() {
        return rollNo;
    }

    public Double getMarks() {
        return marks;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public void setMarks(Double marks) {
        this.marks = marks;
        this.grade = calculateGrade();
    }

    public String calculateGrade() {
        if (marks == null) return "N/A";
        if (marks >= 90) return "A+";
        if (marks >= 75) return "A";
        if (marks >= 60) return "B";
        if (marks >= 50) return "C";
        return "F";
    }

    @Override
    public void displayInfo() {
        System.out.println("Roll No: " + rollNo);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Course: " + course);
        System.out.println("Marks: " + marks);
        System.out.println("Grade: " + grade);
        System.out.println();
    }

    // CSV format for file storage
    public String toCSV() {
        // escape commas if needed (basic)
        return rollNo + "," + escape(name) + "," + escape(email) + "," + escape(course) + "," + marks;
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace(",", " "); // simple escape: replace commas with space
    }

    public static Student fromCSV(String line) throws NumberFormatException {
        String[] parts = line.split(",", -1);
        if (parts.length < 5) return null;
        Integer r = Integer.valueOf(parts[0].trim());
        String n = parts[1].trim();
        String e = parts[2].trim();
        String c = parts[3].trim();
        Double m = Double.valueOf(parts[4].trim());
        return new Student(r, n, e, c, m);
    }
}

// ================= Interface (RecordActions) =================
interface RecordActions {
    void addStudent() throws InvalidInputException;
    void deleteStudentByName() throws StudentNotFoundException;
    void updateStudent() throws StudentNotFoundException, InvalidInputException;
    void searchStudentByName() throws StudentNotFoundException;
    void viewAllStudents();
    void sortByMarksDesc();
    void loadFromFile();
    void saveToFile();
}

// ================= Loader (for multithreaded simulated loading) =================
class Loader implements Runnable {
    private String message;
    private int iterations;
    private int delayMs;

    public Loader(String message, int iterations, int delayMs) {
        this.message = message;
        this.iterations = iterations;
        this.delayMs = delayMs;
    }

    @Override
    public void run() {
        try {
            System.out.print(message);
            for (int i = 0; i < iterations; i++) {
                Thread.sleep(delayMs);
                System.out.print(".");
            }
            System.out.println();
        } catch (InterruptedException e) {
            System.out.println("\nLoading interrupted.");
        }
    }
}

// ================= File Utility =================
class FileUtil {
    private static final String FILENAME = "students.txt";

    public static List<Student> readAll() {
        List<Student> list = new ArrayList<>();
        File file = new File(FILENAME);
        try {
            // show file attributes
            System.out.println("File name: " + file.getName());
            System.out.println("File path: " + file.getAbsolutePath());
            System.out.println("File exists: " + file.exists());
            if (!file.exists()) {
                file.createNewFile(); // create empty file
            }

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    Student s = Student.fromCSV(line);
                    if (s != null) list.add(s);
                } catch (NumberFormatException nfe) {
                    // ignore malformed line
                    System.out.println("Skipping malformed line: " + line);
                }
            }
            br.close();

            // RandomAccessFile demo: read first line if present
            RandomAccessFile raf = new RandomAccessFile(file, "r");
            if (raf.length() > 0) {
                raf.seek(0);
                String first = raf.readLine();
                System.out.println("RandomAccessFile sample read (first line): " + (first == null ? "[empty]" : first));
            }
            raf.close();

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        return list;
    }

    public static void writeAll(Collection<Student> students) {
        File file = new File(FILENAME);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (Student s : students) {
                bw.write(s.toCSV());
                bw.newLine();
            }
            bw.flush();
        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }
}

// ================= StudentManager =================
class StudentManager implements RecordActions {
    private final Map<Integer, Student> studentMap; // key: rollNo
    private final Scanner sc;

    public StudentManager() {
        this.studentMap = new HashMap<>();
        this.sc = new Scanner(System.in);
    }

    // Load on start
    @Override
    public void loadFromFile() {
        List<Student> list = FileUtil.readAll();
        for (Student s : list) {
            if (!studentMap.containsKey(s.getRollNo())) {
                studentMap.put(s.getRollNo(), s);
            } else {
                // duplicate roll in file - keep first
            }
        }
        System.out.println("\nLoaded students from file (" + studentMap.size() + "):\n");
        viewAllStudents();
    }

    @Override
    public void saveToFile() {
        // show loader while saving using thread
        Thread loader = new Thread(new Loader("Saving", 5, 300));
        loader.start();
        try {
            loader.join();
        } catch (InterruptedException e) {
            System.out.println("Save interrupted.");
        }

        FileUtil.writeAll(studentMap.values());
        System.out.println("Saved " + studentMap.size() + " student(s) to file.\n");
    }

    @Override
    public void addStudent() throws InvalidInputException {
        try {
            System.out.print("Enter Roll No: ");
            String rollStr = sc.nextLine().trim();
            if (rollStr.isEmpty()) throw new InvalidInputException("Roll No cannot be empty.");
            Integer roll = Integer.valueOf(Integer.parseInt(rollStr)); // autoboxing via Integer

            if (studentMap.containsKey(roll)) {
                System.out.println("A student with roll no " + roll + " already exists. Add cancelled.");
                return;
            }

            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();
            System.out.print("Enter Email: ");
            String email = sc.nextLine().trim();
            System.out.print("Enter Course: ");
            String course = sc.nextLine().trim();
            System.out.print("Enter Marks: ");
            String marksStr = sc.nextLine().trim();
            if (name.isEmpty() || email.isEmpty() || course.isEmpty() || marksStr.isEmpty())
                throw new InvalidInputException("Fields cannot be empty.");

            Double marks = Double.valueOf(Double.parseDouble(marksStr)); // autoboxing via Double
            if (marks < 0 || marks > 100) throw new InvalidInputException("Marks must be between 0 and 100.");

            // simulate loading with thread
            Thread loader = new Thread(new Loader("Adding student", 6, 250));
            loader.start();
            loader.join();

            Student s = new Student(roll, name, email, course, marks);
            studentMap.put(roll, s);
            System.out.println("\nStudent added successfully:\n");
            s.displayInfo();

        } catch (NumberFormatException nfe) {
            throw new InvalidInputException("Invalid numeric input.");
        } catch (InterruptedException ie) {
            System.out.println("Interrupted during add.");
        } 
    }

    @Override
    public void deleteStudentByName() throws StudentNotFoundException {
        System.out.print("Enter name to delete: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        Iterator<Map.Entry<Integer, Student>> it = studentMap.entrySet().iterator();
        boolean removed = false;
        while (it.hasNext()) {
            Map.Entry<Integer, Student> e = it.next();
            if (e.getValue().name.equalsIgnoreCase(name)) {
                it.remove();
                removed = true;
            }
        }

        if (!removed) throw new StudentNotFoundException("Student record not found for name: " + name);
        System.out.println("Student record(s) deleted for name: " + name);
    }

    @Override
    public void updateStudent() throws StudentNotFoundException, InvalidInputException {
        System.out.print("Enter roll no to update: ");
        String rollStr = sc.nextLine().trim();
        if (rollStr.isEmpty()) throw new InvalidInputException("Roll no cannot be empty.");

        try {
            Integer roll = Integer.valueOf(rollStr);
            if (!studentMap.containsKey(roll)) throw new StudentNotFoundException("Student not found with roll: " + roll);

            Student s = studentMap.get(roll);
            System.out.println("Current details:");
            s.displayInfo();

            System.out.print("Enter new Course (leave blank to keep): ");
            String course = sc.nextLine().trim();
            if (!course.isEmpty()) s.setCourse(course);

            System.out.print("Enter new Marks (leave blank to keep): ");
            String marksStr = sc.nextLine().trim();
            if (!marksStr.isEmpty()) {
                Double marks = Double.valueOf(marksStr);
                if (marks < 0 || marks > 100) throw new InvalidInputException("Marks must be 0..100");
                s.setMarks(marks);
            }

            System.out.println("Updated student:");
            s.displayInfo();

        } catch (NumberFormatException nfe) {
            throw new InvalidInputException("Invalid roll or marks input.");
        }
    }

    @Override
    public void searchStudentByName() throws StudentNotFoundException {
        System.out.print("Enter name to search: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        boolean found = false;
        for (Student s : studentMap.values()) {
            if (s.name.equalsIgnoreCase(name)) {
                System.out.println("Student Info:");
                s.displayInfo();
                found = true;
            }
        }

        if (!found) throw new StudentNotFoundException("No student found with name: " + name);
    }

    @Override
    public void viewAllStudents() {
        if (studentMap.isEmpty()) {
            System.out.println("No students to display.\n");
            return;
        }
        System.out.println("All Students:\n");
        for (Student s : studentMap.values()) {
            s.displayInfo();
        }
    }

    @Override
    public void sortByMarksDesc() {
        if (studentMap.isEmpty()) {
            System.out.println("No students to sort.\n");
            return;
        }
        List<Student> list = new ArrayList<>(studentMap.values());
        // sort descending by marks using Comparator
        Collections.sort(list, new Comparator<Student>() {
            @Override
            public int compare(Student a, Student b) {
                return Double.compare(b.getMarks(), a.getMarks());
            }
        });

        System.out.println("Sorted Student List by Marks (desc):\n");
        Iterator<Student> it = list.iterator();
        while (it.hasNext()) {
            it.next().displayInfo();
        }
    }
}

// ================= Main Application =================
public class StudentFileSystem{
    public static void main(String[] args) {
        StudentManager manager = new StudentManager();
        manager.loadFromFile();

        Scanner sc = new Scanner(System.in);

        MENU:
        while (true) {
            System.out.println("===== Capstone Student Menu =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search by Name");
            System.out.println("4. Delete by Name");
            System.out.println("5. Sort by Marks");
            System.out.println("6. Update Student (by roll)");
            System.out.println("7. Save and Exit");
            System.out.print("Enter choice: ");

            String choiceStr = sc.nextLine().trim();
            if (choiceStr.isEmpty()) {
                System.out.println("Please enter a choice.\n");
                continue;
            }

            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid choice. Enter number 1-7.\n");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        manager.addStudent();
                        break;
                    case 2:
                        manager.viewAllStudents();
                        break;
                    case 3:
                        manager.searchStudentByName();
                        break;
                    case 4:
                        manager.deleteStudentByName();
                        break;
                    case 5:
                        manager.sortByMarksDesc();
                        break;
                    case 6:
                        manager.updateStudent();
                        break;
                    case 7:
                        manager.saveToFile();
                        System.out.println("Saved and exiting.");
                        break MENU;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (StudentNotFoundException snfe) {
                System.out.println("Error: " + snfe.getMessage() + "\n");
            } catch (InvalidInputException iie) {
                System.out.println("Invalid input: " + iie.getMessage() + "\n");
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage() + "\n");
            }
        }

        sc.close();
    }
}
