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
public class Coach  {
  private int coachId;
    private String name;
    private int experience;
    private String skill;
    private String specialization;
    private String username;
private String password;

    // Constructor
    public Coach(int coachId, String name,
                 int experience, String skill,
                 String specialization) {

        this.coachId = coachId;
        this.name = name;
        this.experience = experience;
        this.skill = skill;
        this.specialization = specialization;
    }

    // Getters
    public int getCoachId() {
        return coachId;
    }

    public String getName() {
        return name;
    }

    public int getExperience() {
        return experience;
    }

    public String getSkill() {
        return skill;
    }

    public String getSpecialization() {
        return specialization;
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


    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    // For JComboBox display
    @Override
    public String toString() {
        return name + " (" + skill + ")";
    }
}
