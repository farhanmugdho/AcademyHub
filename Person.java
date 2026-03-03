/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package features;

/**
 *
 * @author SnS
 */
public  abstract class Person {
    
    private int id;
    private String name;
    private String username;
    private String password;

    // Constructor
    public Person(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Encapsulation (Getters & Setters)
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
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

    // Abstract method (must be implemented)
    public abstract void displayInfo();
    
    
}
