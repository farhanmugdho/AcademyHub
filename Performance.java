/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package football;

import java.util.ArrayList;

/**
 *
 * @author SnS
 */
public class Performance {
    private int playerId; // link to the player
    private int latestMarks;
    private ArrayList<Integer> allMarks; // optional, to track all marks

    public Performance(int playerId) {
        this.playerId = playerId;
        this.latestMarks = 0;
        this.allMarks = new ArrayList<>();
    }

    // Getter for latest marks
    public int getLatestMarks() {
        return latestMarks;
    }

    // Getter for playerId
    public int getPlayerId() {
        return playerId;
    }

    // Add new marks
    public void setMarks(int marks) {
        this.latestMarks = marks;
        this.allMarks.add(marks); // track all marks
    }

    // Optional: get all marks
    public ArrayList<Integer> getAllMarks() {
        return allMarks;
    }
}
