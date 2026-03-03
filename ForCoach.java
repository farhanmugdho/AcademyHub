/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package features;

/**
 *
 * @author SnS
 */
public class ForCoach extends Person {
    
    private int experience;
    private String skill;
    private String specialization;

    public ForCoach(int id, String name,
                 int experience,
                 String skill,
                 String specialization) {

        super(id, name);

        this.experience = experience;
        this.skill = skill;
        this.specialization = specialization;
    }

    // Getters
    public int getExperience() {
        return experience;
    }

    public String getSkill() {
        return skill;
    }

    public String getSpecialization() {
        return specialization;
    }

    // Polymorphism
    @Override
    public void displayInfo() {

        System.out.println("Coach Info");
        System.out.println("ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Experience: " + experience);
        System.out.println("Skill: " + skill);
        System.out.println("Specialization: " + specialization);
    }

    @Override
    public String toString() {
        return getName() + " (" + skill + ")";
    }
    
    
}
