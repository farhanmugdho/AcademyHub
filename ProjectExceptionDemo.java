/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package features;

/**
 *
 * @author SnS
 */
public class ProjectExceptionDemo {
    
    
    /* ================================
       CUSTOM EXCEPTION (INNER CLASS)
       ================================ */
    static class ProjectException extends Exception {

        public ProjectException(String msg) {
            super(msg);
        }
    }

    /* ================================
       VALIDATION METHODS (throws)
       ================================ */

    // Check Player Age
    public static void checkAge(int age) throws ProjectException {

        if (age < 10 || age > 60) {
            throw new ProjectException("Invalid Age! Age must be 10 - 60.");
        }
    }

    // Check Performance Marks
    public static void checkMarks(int marks) throws ProjectException {

        if (marks < 0 || marks > 100) {
            throw new ProjectException("Invalid Marks! Must be 0 - 100.");
        }
    }

    // Check Fee Amount
    public static void checkFee(double fee) throws ProjectException {

        if (fee < 0) {
            throw new ProjectException("Invalid Fee! Cannot be negative.");
        }
    }

    // Check Login (Demo)
    public static void checkLogin(String user, String pass)
            throws ProjectException {

        String realUser = "admin";
        String realPass = "1234";

        if (!user.equals(realUser)
                || !pass.equals(realPass)) {

            throw new ProjectException("Login Failed!");
        }
    }

    /* ================================
       MAIN METHOD (try-catch)
       ================================ */

    public static void main(String[] args) {

        try {

            System.out.println("Checking Player Age...");
            checkAge(8); // ❌ Wrong

            System.out.println("Checking Marks...");
            checkMarks(90);

            System.out.println("Checking Fee...");
            checkFee(500);

            System.out.println("Checking Login...");
            checkLogin("admin", "1234");

            System.out.println("All Data Valid ✔");

        }
        catch (ProjectException e) {

            // Handle custom exception
            System.out.println("Error: " + e.getMessage());
        }

        catch (Exception e) {

            // Handle unknown exception
            System.out.println("System Error: " + e);
        }

        finally {

            System.out.println("Exception Handling Completed.");
        }
    }
    
}
