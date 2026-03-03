/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package features;
import java.util.ArrayList;
/**
 *
 * @author SnS
 */
public class ForPlayer extends Person {
    
    private int age;
    private ForSport sport;
    private ForCoach coach;
    private ForFee fee;
    private ForPerformance performance;
    private ArrayList<ForAttendance> attendanceList;

    // Constructor
    public ForPlayer(int id, String name, int age) {
        super(id, name); // Parent constructor
        this.age = age;
        this.attendanceList = new ArrayList<>();
        this.performance = new ForPerformance(id);
    }

    // Encapsulation
    public int getAge() {
        return age;
    }

    public void setSport(ForSport sport) {
        this.sport = sport;
    }

    public void setCoach(ForCoach coach) {
        this.coach = coach;
    }

    public void setFee(ForFee fee) {
        this.fee = fee;
    }

    public void addAttendance(ForAttendance a) {
        attendanceList.add(a);
    }

    public void addMarks(int marks) {
        performance.setMarks(marks);
    }

    // Polymorphism (Override)
    @Override
    public void displayInfo() {

        System.out.println("Player Info");
        System.out.println("ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Age: " + age);

        System.out.println("Sport: " +
                (sport != null ? sport.getSportName() : "None"));

        System.out.println("Coach: " +
                (coach != null ? coach.getName() : "None"));

        System.out.println("Marks: " +
                performance.getLatestMarks());
    }
    
}
