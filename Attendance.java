/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cricket;

/**
 *
 * @author SnS
 */
public class Attendance {
    
    
    
     

   
  
    private String month;
    private int presentDays;
    private int absentDays;

    public Attendance(String month,
                            int presentDays, int absentDays) {

        
        this.month = month;
        this.presentDays = presentDays;
        this.absentDays = absentDays;
    }

    public String getSummary() {
        return 
               ", Month: " + month +
               ", Present: " + presentDays +
               ", Absent: " + absentDays;
    }

    
    

    public String getMonth() {
        return month;
    }
    public int  getPresentDays() {
        return presentDays;
    }

    public int  getAbsentDays() {
        
        return absentDays;
    }
}

