/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package features;

/**
 *
 * @author SnS
 */
public class ForAttendance {
    
    private String month;
    private int present;
    private int absent;

    public ForAttendance(String month,
                      int present,
                      int absent) {

        this.month = month;
        this.present = present;
        this.absent = absent;
    }

    public String getSummary() {

        return "Month: " + month +
               ", Present: " + present +
               ", Absent: " + absent;
    }
    
    
}
