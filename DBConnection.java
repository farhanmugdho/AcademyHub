/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;
import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author SnS
 */
public class DBConnection {
    
    private static final String URL = "jdbc:sqlite:database/sports.db";

    public static Connection getConnection() {

        try {
            Class.forName("org.sqlite.JDBC");
            return DriverManager.getConnection(URL);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
}
