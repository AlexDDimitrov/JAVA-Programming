package JavaDatabaseConnectivity;

// video where its shown how to connect and install the JDBC:
// https://www.udemy.com/course/java-the-complete-java-developer-course/learn/lecture/40881022#content

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;

public class EstablishingDatabaseConnection {
    private final static String CONN_STRING = "jdbc:mysql://localhost:3306/music";


    public static void main(String[] args) {

        String username = JOptionPane.showInputDialog(
                null, "Enter DB Username"
        );

        JPasswordField pf = new JPasswordField();
        int okCxl = JOptionPane.showConfirmDialog(null, pf,
                "Enter DB password", JOptionPane.OK_CANCEL_OPTION);
        final char[] password = (okCxl == JOptionPane.OK_OPTION) ? pf.getPassword() : null;

        // Method 1:
//        try (Connection connection = DriverManager.getConnection(
//                CONN_STRING, username, String.valueOf(password))) {
//            System.out.println("Success!! Connection made to the music db");
//            Arrays.fill(password, ' ');
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }

        // Method 2:
//        var dataSource = new MysqlDataSource();
//        dataSource.setURL(CONN_STRING);
//        try (Connection connection = dataSource.getConnection(
//                username, String.valueOf(password)
//        )) {
//            System.out.println("Success!! Connection made to the music db");
//            Arrays.fill(password, ' ');
//            // ^ good practice!
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }

        // Method 3: (My favourite of the three <-> its simular to how you do it in python using dotenv and sql alchemy)
        var dataSource = new MysqlDataSource();
        dataSource.setServerName("localhost");
        dataSource.setPort(3306);
        dataSource.setDatabaseName("music");
        try (Connection connection = dataSource.getConnection(
                username, String.valueOf(password)
        )) {
            System.out.println("Success!! Connection made to the music db");
            Arrays.fill(password, ' ');
            // ^ good practice!
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
