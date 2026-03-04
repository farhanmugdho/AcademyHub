/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cricket;

import java.util.ArrayList;

/**
 *
 * @author SnS
 */
public class Player  {
    
    private int playerId;
    private String name;
    private int age;
    private String username;
    private String password;
    private String comment;
    private Sport sport;      // Sport chosen from JComboBox
    private Coach coach; 
    private Fee fee;// Assigned coach from JComboBox
     private int performanceMarks;
    private ArrayList<Attendance>attendanceList;

    // Constructor for creating a new player
    public Player(int playerId, String name, int age) {
        this.playerId = playerId;
        this.name = name;
        this.age = age;
        this.performanceMarks=0;
        this.attendanceList=new ArrayList<>();
        
    }
    
public void addAttendance(Attendance att) {
        attendanceList.add(att);
    }

    // Get all attendance
    public ArrayList<Attendance> getAttendanceList() {
        return attendanceList;
    }
   

    // Getters & Setters
    public int getPlayerId() {
        return playerId;
    }
public Fee getFee() {
    return fee;
}

public void setFee(Fee fee) {
    this.fee = fee;
}
public void setUsername(String username) {
    this.username = username;
}

public void setPassword(String password) {
    this.password = password;
}
public String getUsername() {
    return username;
}

public String getPassword() {
    return password;
}

public String getComment() {
    return comment;
}

public void setComment(String comment) {
    this.comment = comment;
}
    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public Sport getSport() {
        return sport;
    }

    public void setSport(Sport sport) {
        this.sport = sport;
    }

    public Coach getCoach() {
        return coach;
    }

    public void setCoach(Coach coach) {
        this.coach = coach;
    }
    
public String getSportName() {
    return (sport != null) ? sport.getSportName() : "Not assigned";
}

public String getCoachName() {
    return (coach != null) ? coach.getName() : "Not assigned";
}

    public int getPerformanceMarks() {
        return performanceMarks;
    }

    public void setPerformanceMarks(int performanceMarks) {
        this.performanceMarks = performanceMarks;
        
    }

   

    

    // Display info (optional helper)
    public void displayInfo() {
        System.out.println(
            "ID: " + playerId +
            ", Name: " + name +
            ", Age: " + age +
            ", Sport: " + (sport != null ? sport.getSportName() : "Not Assigned") +
            ", Coach: " + (coach != null ? coach.getName() : "Not Assigned") +
            ", Latest Marks: " + performanceMarks
        );
    }
    
    
    
    
}