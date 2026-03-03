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
public class ForPerformance {
    
   private int playerId;
    private int latestMarks;
    private ArrayList<Integer> history;

    public ForPerformance(int playerId) {

        this.playerId = playerId;
        this.history = new ArrayList<>();
    }

    public void setMarks(int marks) {

        latestMarks = marks;
        history.add(marks);
    }

    public int getLatestMarks() {
        return latestMarks;
    }

    public ArrayList<Integer> getHistory() {
        return history;
    } 
    
    
}
