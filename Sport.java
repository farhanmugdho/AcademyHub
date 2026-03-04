/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cricket;

/**
 *
 * @author SnS
 */
public class Sport {
    
  private String sportName;
    private int baseFee;

    // Constructor
    public Sport(String sportName, int baseFee) {
        this.sportName = sportName;
        this.baseFee = baseFee;
    }

    // Getters
    public String getSportName() {
        return sportName;
    }

    public int getBaseFee() {
        return baseFee;
    }

    // Setters
    public void setSportName(String sportName) {
        this.sportName = sportName;
    }

    public void setBaseFee(int baseFee) {
        this.baseFee = baseFee;
    }

    // For JComboBox display
    @Override
    public String toString() {
        return sportName;
    }
}
