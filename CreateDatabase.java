import java.sql.Connection;
import java.sql.Statement;
import java.sql.DriverManager;
// import java.sql.ResultSet;
// import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class CreateDatabase 
{

    final static String CREATE_KOMANDA_TABLE = 
        "CREATE TABLE Komandas " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " nosaukums NVARCHAR(255))";
    final static String CREATE_SPELETAJS_TABLE = 
        "CREATE TABLE Speletaji " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " vards NVARCHAR(255), " +
        " uzvards NVARCHAR(255), " +
        " numurs INT, " +
        " komanda_id INT, " +
        " loma CHAR(1), " +
        " FOREIGN KEY (komanda_id) REFERENCES Komandas(id))";
    final static String CREATE_TIESNESIS_TABLE = 
        "CREATE TABLE Tiesnesi " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " vards NVARCHAR(255), " +
        " uzvards NVARCHAR(255))";
    final static String CREATE_SPELE_TABLE = 
        "CREATE TABLE Speles " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " datums DATE, " +
        " vieta NVARCHAR(255), " +
        " komanda1_id INT, " +
        " komanda2_id INT, " +
        " vadosais_tiesnesis_id INT, " +
        " linijtiesnesis1_id INT, " +
        " linijtiesnesis2_id INT, " +
        " FOREIGN KEY (komanda1_id) REFERENCES Komandas(id), " +
        " FOREIGN KEY (komanda2_id) REFERENCES Komandas(id), " +
        " FOREIGN KEY (vadosais_tiesnesis_id) REFERENCES Tiesnesi(id), " +
        " FOREIGN KEY (linijtiesnesis1_id) REFERENCES Tiesnesi(id), " +
        " FOREIGN KEY (linijtiesnesis2_id) REFERENCES Tiesnesi(id))";
    final static String CREATE_VARTI_TABLE = 
        "CREATE TABLE Varti " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " speletajs_id INT, " +
        " laiks INT, " +
        " veids CHAR(1), " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (speletajs_id) REFERENCES Speletaji(id))";
    final static String CREATE_PIESPELES_TABLE =
        "CREATE TABLE Piespeles " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " varti_id INT, " +
        " speletajs_id INT, " +
        " FOREIGN KEY (varti_id) REFERENCES Varti(id), " +
        " FOREIGN KEY (speletajs_id) REFERENCES Speletaji(id))";
    final static String CREATE_SODI_TABLE =
        "CREATE TABLE Sodi " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " speletajs_id INT, " +
        " laiks INT, " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (speletajs_id) REFERENCES Speletaji(id))";
    final static String CREATE_MAINAS_TABLE =
        "CREATE TABLE Mainas " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " laiks INT, " +
        " speletajs_uziet INT, " +
        " speletajs_noiet INT, " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (speletajs_uziet) REFERENCES Speletaji(id), " +
        " FOREIGN KEY (speletajs_noiet) REFERENCES Speletaji(id))";
    final static String CREATE_PIETEIKTIE_SPELETAJI_TABLE =
        "CREATE TABLE Pieteiktie_Speletaji " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " speletajs_id INT, " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (speletajs_id) REFERENCES Speletaji(id))";
    final static String CREATE_PAMATSASTAVS_TABLE =
        "CREATE TABLE Pamatsastavs " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " speletajs_id INT, " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (speletajs_id) REFERENCES Speletaji(id))";

    public static void main(String args[])
    {
        final String DATABASE_URL = "jdbc:mysql://localhost/";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL, "arnis", "arnis");
            Statement statement = connection.createStatement()
        )
        {
            statement.executeUpdate("DROP DATABASE IF EXISTS FUTBOLS");
            statement.executeUpdate("CREATE DATABASE FUTBOLS");
            statement.executeUpdate("USE FUTBOLS");

            statement.executeUpdate(CREATE_KOMANDA_TABLE);
            statement.executeUpdate(CREATE_SPELETAJS_TABLE);
            statement.executeUpdate(CREATE_TIESNESIS_TABLE);
            statement.executeUpdate(CREATE_SPELE_TABLE);
            statement.executeUpdate(CREATE_VARTI_TABLE);
            statement.executeUpdate(CREATE_PIESPELES_TABLE);
            statement.executeUpdate(CREATE_SODI_TABLE);
            statement.executeUpdate(CREATE_MAINAS_TABLE);
            statement.executeUpdate(CREATE_PIETEIKTIE_SPELETAJI_TABLE);
            statement.executeUpdate(CREATE_PAMATSASTAVS_TABLE);

            System.out.println("Database and tables created successfully.");
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }                                                   
    } 
}
