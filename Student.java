import java.io.*;

public class Student implements Serializable {
    private String name;
    private int rollNumber;
    private double[] grades;
    private static final int NUM_SUBJECTS = 5;
    

    public Student(String name, int rollNumber, double[] grades) {
        this.name = name;
        this.rollNumber = rollNumber;
        

        if (grades.length != NUM_SUBJECTS) {
            throw new IllegalArgumentException("Exactly " + NUM_SUBJECTS + " grades are required");
        }
        
        for (double grade : grades) {
            if (grade < 0 || grade > 100) {
                throw new IllegalArgumentException("Grades must be between 0 and 100");
            }
        }
        
        this.grades = grades.clone();
    }
    
    public double calculateTotalMarks() {
        double total = 0;
        for (double grade : grades) {
            total += grade;
        }
        return total;
    }

    public double calculateAverageMarks() {
        return calculateTotalMarks() / NUM_SUBJECTS;
    }

    public String determineGrade() {
        double average = calculateAverageMarks();
        
        if (average >= 90) return "A";
        else if (average >= 80) return "B";
        else if (average >= 70) return "C";
        else if (average >= 60) return "D";
        else return "F";
    }
    
    public String getName() { return name; }
    public int getRollNumber() { return rollNumber; }
    public double[] getGrades() { return grades.clone(); }
    
    @Override
    public String toString() {
        return String.format("Name: %s, Roll: %d, Total: %.2f, Average: %.2f, Grade: %s",
                name, rollNumber, calculateTotalMarks(), calculateAverageMarks(), determineGrade());
    }
    public String toFileFormat() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(",")
          .append(rollNumber).append(",");
        
        for (int i = 0; i < grades.length; i++) {
            sb.append(grades[i]);
            if (i < grades.length - 1) sb.append(",");
        }
        
        sb.append(",").append(calculateTotalMarks()).append(",")
          .append(calculateAverageMarks()).append(",")
          .append(determineGrade());
        
        return sb.toString();
    }
}