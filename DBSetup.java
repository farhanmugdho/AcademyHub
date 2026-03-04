/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.DriverManager;
/**
 *
 * @author SnS
 */
public class DBSetup {
    
    private static final String URL = "jdbc:sqlite:database/sports.db";

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL)) {

            Statement st = con.createStatement();

            // Players Table
            st.execute("""
                CREATE TABLE IF NOT EXISTS players (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    age INTEGER,
                    sport TEXT,
                    coach TEXT
                );
            """);

            // Coaches Table
            st.execute("""
                CREATE TABLE IF NOT EXISTS coaches (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                       skill TEXT,
                    experience INTEGER,
                    specialization TEXT
                );
            """);

            // Attendance Table
            st.execute("""
                CREATE TABLE IF NOT EXISTS attendance (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_id INTEGER,
                    player_name TEXT,
                    month TEXT,
                    present INTEGER,
                    absent INTEGER
                );
            """);

            // Fees Table
            st.execute("""
                CREATE TABLE IF NOT EXISTS fees (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_id INTEGER,
                    player_name TEXT,
                    sport TEXT,
                    fee REAL
                );
            """);

            // Marks Table
            st.execute("""
                CREATE TABLE IF NOT EXISTS marks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_id INTEGER,
                    player_name TEXT,
                    marks INTEGER
                );
            """);

            System.out.println("✅ All tables created successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}
