package JavaDatabaseConnectivity;

//https://docs.oracle.com/en/database/oracle/oracle-database/19/sqlrf/Oracle-Compliance-To-Core-SQL2011.html
// only for oracle's db



import com.mysql.cj.jdbc.MysqlDataSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.Scanner;

public class RetrievingData {
    static void main(String[] args) {
        Properties properties =new Properties();
        try {
            properties.load(Files.newInputStream(Path.of("music.properties"),
                    StandardOpenOption.READ));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        var dataSource = new MysqlDataSource();
        dataSource.setServerName(properties.getProperty("serverName"));
        dataSource.setPort(Integer.parseInt(properties.getProperty("port")));
        dataSource.setDatabaseName(properties.getProperty("databaseName"));

//        Scanner scanner = new Scanner(System.in);
//        System.out.println("Enter an Album Name: ");


//        String albumName = scanner.nextLine();
//        String query = "SELECT * FROM music.albumview WHERE album_name = '%s'".formatted(albumName);

//        String artistId = scanner.nextLine();
//        int artistid = Integer.parseInt(artistId);
//        String query = "SELECT * FROM music.artists WHERE artist_id=%d".formatted(artistid);

//        String query = "SELECT * FROM music.artists LIMIT 10";
        //                                            ^ not supported by ANSI SQL

//        String query = """
//            WITH RankedRows AS (
//                SELECT *,
//                ROW_NUMBER() OVER (ORDER BY artist_id) AS row_num
//                FROM music.artists
//            )
//            SELECT *
//                FROM RankedRows
//            WHERE row_num <= 10""";
        //  ^ should work in any db (ofcourse SQL based databases)

        try {
            dataSource.setMaxRows(10);
            //         ^ another way of avoiding the LIMIT keyword that is not supported by ANSI SQL
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        String query = "SELECT * FROM music.artists";

        try (var connection = dataSource.getConnection(properties.getProperty("user"),
                properties.getProperty("password"));
             Statement statement = connection.createStatement();
        ) {
            //  ^System.getenv("MYSQL_PASS") if using Edit Configuration in the Run menu
            System.out.println("Success");
            ResultSet resultSet = statement.executeQuery(query);

            var meta = resultSet.getMetaData();
//            for (int i = 1; i <= meta.getColumnCount(); i++) {
//                System.out.printf("%d %s %s %n",
//                        i,
//                        meta.getColumnName(i),
//                        meta.getColumnTypeName(i));
//            }
            System.out.println("========");
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                System.out.printf("%-15s", meta.getColumnName(i).toUpperCase());
            }
            System.out.println();
            while (resultSet.next()) {
//                System.out.printf("%d %s %s %n",
//                        resultSet.getInt("track_number"),
//                        resultSet.getString("artist_name"),
//                        resultSet.getString("song_title"));
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    System.out.printf("%-15s", resultSet.getString(i));
                }
                System.out.println();
            }


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
