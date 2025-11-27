import java.io.*;
import java.util.*;
import java.util.ArrayList;


// ============= STUDENT CLASS =============
class Student {
    int rollNo;
    String name;
    String email;
    String course;
    double marks;

    public Student(int rollNo, String name, String email, String course, double marks) {
        this.rollNo = rollNo;
        this.name = name;
        this.email = email;
        this.course = course;
        this.marks = marks;
    }

    public String toFileString() {
        return rollNo + "," + name + "," + email + "," + course + "," + marks;
    }

    public void display() {
        System.out.println("Roll No: " + rollNo);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Course: " + course);
        System.out.println("Marks: " + marks);
        System.out.println();
    }
}

// ============= FILE UTILITY CLASS =============
class FileUtil {
    private static final String FILE_NAME = "students.txt";

    public static ArrayList<Student> readFromFile() {
        ArrayList<Student> list = new ArrayList<>();

        try {
            File file = new File(FILE_NAME);

            // File Attributes demo
            System.out.println("File Name: " + file.getName());
            System.out.println("File Path: " + file.getAbsolutePath());
            System.out.println("File Exists: " + file.exists());

            if (!file.exists()) {
                file.createNewFile();
            }

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length == 5) {
                        int roll = Integer.parseInt(data[0]);
                        String name = data[1];
                        String email = data[2];
                        String course = data[3];
                        double marks = Double.parseDouble(data[4]);
                        
                        list.add(new Student(roll, name, email, course, marks));
                    }
                }
            }

            try ( // RandomAccessFile Demo (reading randomly)
                    RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                if (raf.length() > 0) {
                    System.out.println("\nRandomAccessFile Sample Read:");
                    raf.seek(0);
                    System.out.println(raf.readLine());
                }
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading file!");
        }

        return list;
    }

    public static void writeToFile(ArrayList<Student> list) {
        try {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
                for (Student s : list) {
                    bw.write(s.toFileString());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error writing file!");
        }
    }
}

// ============= STUDENT MANAGER =============
class StudentManager {
    ArrayList<Student> students = new ArrayList<>();
    Scanner sc = new Scanner(System.in);

    public void loadStudents() {
        students = FileUtil.readFromFile();

        System.out.println("\nLoaded students from file:");
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            it.next().display();
        }
    }

    public void addStudent() {
        System.out.print("Enter Roll No: ");
        int roll = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Course: ");
        String course = sc.nextLine();

        System.out.print("Enter Marks: ");
        double marks = Double.parseDouble(sc.nextLine());

        students.add(new Student(roll, name, email, course, marks));
        System.out.println("Student Added Successfully!");
    }

    public void viewAllStudents() {
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            it.next().display();
        }
    }

    public void searchByName() {
        System.out.print("Enter Name to Search: ");
        String search = sc.nextLine();

        boolean found = false;
        for (Student s : students) {
            if (s.name.equalsIgnoreCase(search)) {
                s.display();
                found = true;
            }
        }
        if (!found) {
            System.out.println("Student not found!");
        }
    }

    public void deleteByName() {
        System.out.print("Enter Name to Delete: ");
        String del = sc.nextLine();

        Iterator<Student> it = students.iterator();
        boolean found = false;

        while (it.hasNext()) {
            Student s = it.next();
            if (s.name.equalsIgnoreCase(del)) {
                it.remove();
                found = true;
                System.out.println("Student deleted!");
            }
        }

        if (!found) {
            System.out.println("Student not found!");
        }
    }

    public void sortByMarks() {
        students.sort(new Comparator<Student>() {
            @Override
            public int compare(Student s1, Student s2) {
                return Double.compare(s2.marks, s1.marks);
            }
        });

        System.out.println("\nSorted Student List by Marks:");
        viewAllStudents();
    }

    public void saveAndExit() {
        FileUtil.writeToFile(students);
        System.out.println("Data saved to file. Exiting...");
        System.exit(0);
    }
}

// ============= MAIN CLASS =============
public class StudentReadSystem {
    public static void main(String[] args) {

        StudentManager manager = new StudentManager();
        manager.loadStudents();

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("===== Capstone Student Menu =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search by Name");
            System.out.println("4. Delete by Name");
            System.out.println("5. Sort by Marks");
            System.out.println("6. Save and Exit");
            System.out.print("Enter choice: ");

            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1 -> manager.addStudent();
                case 2 -> manager.viewAllStudents();
                case 3 -> manager.searchByName();
                case 4 -> manager.deleteByName();
                case 5 -> manager.sortByMarks();
                case 6 -> manager.saveAndExit();
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}
