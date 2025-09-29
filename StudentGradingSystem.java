import java.io.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class StudentGradingSystem {
    private static final String FILE_NAME = "students.txt";
    private static final int NUM_STUDENTS = 3;
    private static final int NUM_SUBJECTS = 5;
    private static Scanner scanner = new Scanner(System.in);
    private static Set<Integer> usedRollNumbers = new HashSet<>(); // Track used roll numbers
    
    public static void main(String[] args) {
        System.out.println("=== Student Grading System ===\n");
        
        try {
            List<Student> students = acceptStudentInformation();
            saveStudentsToFile(students);
            System.out.println("\nStudent information saved to " + FILE_NAME);
            
            System.out.println("\n=== Reading from file ===");
            readAndDisplayStudents();
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
            usedRollNumbers.clear(); // Clean up
        }
    }
    
    private static List<Student> acceptStudentInformation() {
        List<Student> students = new ArrayList<>();
        usedRollNumbers.clear(); // Reset for each run
        
        for (int i = 0; i < NUM_STUDENTS; i++) {
            System.out.println("\nEnter details for Student " + (i + 1) + ":");
            
            try {
                String name = getValidatedName("Enter name: ");
                int rollNumber = getValidatedUniqueRollNumber("Enter roll number: ");
                
                double[] grades = new double[NUM_SUBJECTS];
                String[] subjects = {"Math", "Science", "English", "History", "Art"};
                
                for (int j = 0; j < NUM_SUBJECTS; j++) {
                    grades[j] = getValidatedGrade("Enter grade for " + subjects[j] + " (0-100): ");
                }
                
                Student student = new Student(name, rollNumber, grades);
                students.add(student);
                usedRollNumbers.add(rollNumber); // Mark as used
                System.out.println("Student added: " + student);
                
            } catch (Exception e) {
                System.err.println("Error creating student: " + e.getMessage());
                i--;
            }
        }
        return students;
    }

    private static int getValidatedUniqueRollNumber(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int rollNumber = Integer.parseInt(scanner.nextLine());
                
                if (rollNumber < 0) {
                    throw new IllegalArgumentException("Roll number cannot be negative");
                }
                
                if (rollNumber == 0) {
                    throw new IllegalArgumentException("Roll number cannot be zero");
                }
                
                // Check if roll number is already used
                if (usedRollNumbers.contains(rollNumber)) {
                    throw new IllegalArgumentException("Roll number " + rollNumber + " is already assigned to another student. Please use a different roll number.");
                }
                
                return rollNumber;
                
            } catch (NumberFormatException e) {
                System.err.println("Invalid input! Please enter a valid integer.");
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            }
        }
    }
    
    private static String getValidatedName(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String name = scanner.nextLine().trim();
                
                if (name.isEmpty()) {
                    throw new IllegalArgumentException("Name cannot be empty");
                }
                
                if (!name.matches("^[a-zA-Z\\s\\-'\\\\.]+$")) {
                    throw new IllegalArgumentException("Name can only contain letters, spaces, hyphens, and apostrophes");
                }
                
                if (name.length() < 2) {
                    throw new IllegalArgumentException("Name must be at least 2 characters long");
                }
                
                name = capitalizeName(name);
                return name;
                
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid name: " + e.getMessage());
            }
        }
    }
    
    private static String capitalizeName(String name) {
        String[] words = name.split("\\s+");
        StringBuilder capitalized = new StringBuilder();
        
        for (String word : words) {
            if (!word.isEmpty()) {
                if (capitalized.length() > 0) {
                    capitalized.append(" ");
                }
                capitalized.append(Character.toUpperCase(word.charAt(0)))
                           .append(word.substring(1).toLowerCase());
            }
        }
        return capitalized.toString();
    }
    
    private static double getValidatedGrade(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double grade = Double.parseDouble(scanner.nextLine());
                if (grade < 0 || grade > 100) {
                    throw new IllegalArgumentException("Grade must be between 0 and 100");
                }
                return grade;
            } catch (NumberFormatException e) {
                System.err.println("Invalid input! Please enter a valid number.");
            }
        }
    }
    
    private static void saveStudentsToFile(List<Student> students) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            writer.println("Name,Roll Number,Math,Science,English,History,Art,Total,Average,Grade");
            
            for (Student student : students) {
                writer.println(student.toFileFormat());
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Error writing to file: " + e.getMessage());
        }
    }
    
    private static void readAndDisplayStudents() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            boolean isFirstLine = true;
            
            System.out.printf("%-15s %-12s %-8s %-8s %-8s %-8s %-8s %-8s %-8s %-6s%n",
                    "Name", "Roll Number", "Math", "Science", "English", "History", "Art", "Total", "Average", "Grade");
            System.out.println("-".repeat(100));
            
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                String[] data = line.split(",");
                if (data.length >= 10) {
                    System.out.printf("%-15s %-12s %-8s %-8s %-8s %-8s %-8s %-8.2f %-8.2f %-6s%n",
                            data[0], data[1], data[2], data[3], data[4], data[5], data[6],
                            Double.parseDouble(data[7]), Double.parseDouble(data[8]), data[9]);
                }
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Error reading from file: " + e.getMessage());
        }
    }
}