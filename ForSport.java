/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package features;

/**
 *
 * @author SnS
 */
public class ForSport {
    
    private String sportName;
    private int baseFee;

    public ForSport(String name, int fee) {
        this.sportName = name;
        this.baseFee = fee;
    }

    public String getSportName() {
        return sportName;
    }

    public int getBaseFee() {
        return baseFee;
    }

    @Override
    public String toString() {
        return sportName;
    }
    
    
}
