package futbols;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.DriverManager;
import java.sql.ResultSet;
// import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class CreateDatabase 
{
    final static String DATABASE_URL = "jdbc:mysql://localhost/";

    final static String CREATE_KOMANDA_TABLE = 
        "CREATE TABLE Komandas " +
        "(nosaukums NVARCHAR(255) PRIMARY KEY)";
    final static String CREATE_SPELETAJS_TABLE = 
        "CREATE TABLE Speletaji " +
        "(vards NVARCHAR(255), " +
        " uzvards NVARCHAR(255), " +
        " numurs INT, " +
        " komanda NVARCHAR(255), " +
        " loma CHAR(1), " +
        " FOREIGN KEY (komanda) REFERENCES Komandas(nosaukums), " +
        " CONSTRAINT Speletajs_PK PRIMARY KEY (komanda, numurs))";
    final static String CREATE_TIESNESIS_TABLE = 
        "CREATE TABLE Tiesnesi " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " vards NVARCHAR(255), " +
        " uzvards NVARCHAR(255), " +
        " UNIQUE(vards, uzvards))";
    final static String CREATE_SPELE_TABLE = 
        "CREATE TABLE Speles " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " datums DATE, " +
        " vieta NVARCHAR(255), " +
        " skatitaji INT, " +
        " komanda1 NVARCHAR(255), " +
        " komanda2 NVARCHAR(255), " +
        " vadosais_tiesnesis_id INT, " +
        " linijtiesnesis1_id INT, " +
        " linijtiesnesis2_id INT, " +
        " FOREIGN KEY (komanda1) REFERENCES Komandas(nosaukums), " +
        " FOREIGN KEY (komanda2) REFERENCES Komandas(nosaukums), " +
        " FOREIGN KEY (vadosais_tiesnesis_id) REFERENCES Tiesnesi(id), " +
        " FOREIGN KEY (linijtiesnesis1_id) REFERENCES Tiesnesi(id), " +
        " FOREIGN KEY (linijtiesnesis2_id) REFERENCES Tiesnesi(id), " +
        " UNIQUE(datums, vieta, komanda1, komanda2))";
    final static String CREATE_VARTI_TABLE = 
        "CREATE TABLE Varti " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " komanda NVARCHAR(255), " +
        " speletajs_nr INT, " +
        " laiks INT, " +
        " veids CHAR(1), " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (komanda, speletajs_nr) REFERENCES Speletaji(komanda, numurs))";
    final static String CREATE_PIESPELES_TABLE =
        "CREATE TABLE Piespeles " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " varti_id INT, " +
        " komanda NVARCHAR(255), " +
        " speletajs_nr INT, " +
        " FOREIGN KEY (varti_id) REFERENCES Varti(id), " +
        " FOREIGN KEY (komanda, speletajs_nr) REFERENCES Speletaji(komanda, numurs))";
    final static String CREATE_SODI_TABLE =
        "CREATE TABLE Sodi " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " komanda NVARCHAR(255), " +
        " speletajs_nr INT, " +
        " laiks INT, " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (komanda, speletajs_nr) REFERENCES Speletaji(komanda, numurs))";
    final static String CREATE_MAINAS_TABLE =
        "CREATE TABLE Mainas " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " komanda NVARCHAR(255), " +
        " laiks INT, " +
        " speletajs_uziet INT, " +
        " speletajs_noiet INT, " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (komanda, speletajs_uziet) REFERENCES Speletaji(komanda, numurs), " +
        " FOREIGN KEY (komanda, speletajs_noiet) REFERENCES Speletaji(komanda, numurs)," +
        " FOREIGN KEY (komanda) REFERENCES Komandas(nosaukums))";
    final static String CREATE_PIETEIKTIE_SPELETAJI_TABLE =
        "CREATE TABLE Pieteiktie_Speletaji " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " komanda NVARCHAR(255), " +
        " speletajs_nr INT, " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (komanda, speletajs_nr) REFERENCES Speletaji(komanda, numurs))";
    final static String CREATE_PAMATSASTAVS_TABLE =
        "CREATE TABLE Pamatsastavs " +
        "(id INT AUTO_INCREMENT PRIMARY KEY, " +
        " spele_id INT, " +
        " komanda NVARCHAR(255), " +
        " speletajs_nr INT, " +
        " FOREIGN KEY (spele_id) REFERENCES Speles(id), " +
        " FOREIGN KEY (komanda, speletajs_nr) REFERENCES Speletaji(komanda, numurs))";
    
    public static void initDatabase()
    {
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

    public static void insertKomanda(String nosaukums)
    {
        String insertKomandaSQL = "INSERT INTO Komandas (nosaukums) VALUES (?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertKomandaSQL)
        )
        {
            statement.setString(1, nosaukums);
            statement.executeUpdate();
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }  
    }

    public static void insertSpeletajs(String vards, String uzvards, int numurs, String komanda, char loma)
    {
        String insertSpeletajsSQL = "INSERT INTO Speletaji (vards, uzvards, numurs, komanda, loma) VALUES (?, ?, ?, ?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertSpeletajsSQL)
        )
        {
            statement.setString(1, vards);
            statement.setString(2, uzvards);
            statement.setInt(3, numurs);
            statement.setString(4, komanda);
            statement.setString(5, String.valueOf(loma));
            statement.executeUpdate();
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }  
    }

    public static int insertTiesnesis(String vards, String uzvards)
    {
        String insertTiesnesisSQL = "INSERT INTO Tiesnesi (vards, uzvards) VALUES (?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertTiesnesisSQL, Statement.RETURN_GENERATED_KEYS)
        )
        {
            statement.setString(1, vards);
            statement.setString(2, uzvards);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                else {
                    throw new SQLException("Creating tiesnesis failed, no ID obtained.");
                }
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }
        // ja šis nav jauns tiesnesis, tad atgriežam viņa esošo ID
        return getTiesnesaId(vards, uzvards);
    }

    public static int getTiesnesaId(String vards, String uzvards)
    {
        String getTiesnesisSQL = "SELECT id FROM Tiesnesi WHERE vards = ? AND uzvards = ?";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(getTiesnesisSQL)
        )
        {
            statement.setString(1, vards);
            statement.setString(2, uzvards);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("id");
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }
        return -1;
    }

    public static int insertSpele(String datums, String vieta, int skatitaji, String komanda1, String komanda2, int vadosais_tiesnesis_id, int linijtiesnesis1_id, int linijtiesnesis2_id)
    {
        String insertSpeleSQL = "INSERT INTO Speles (datums, vieta, skatitaji, komanda1, komanda2, vadosais_tiesnesis_id, linijtiesnesis1_id, linijtiesnesis2_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertSpeleSQL, Statement.RETURN_GENERATED_KEYS)
        )
        {
            statement.setString(1, datums);
            statement.setString(2, vieta);
            statement.setInt(3, skatitaji);
            statement.setString(4, komanda1);
            statement.setString(5, komanda2);
            statement.setInt(6, vadosais_tiesnesis_id);
            statement.setInt(7, linijtiesnesis1_id);
            statement.setInt(8, linijtiesnesis2_id);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                else {
                    throw new SQLException("Creating spele failed, no ID obtained.");
                }
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }
        return -1;
    }

    public static int insertVarti(int spele_id, String komanda, int speletajs_nr, int laiks, char veids)
    {
        String insertVartiSQL = "INSERT INTO Varti (spele_id, komanda, speletajs_nr, laiks, veids) VALUES (?, ?, ?, ?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertVartiSQL, Statement.RETURN_GENERATED_KEYS)
        )
        {
            statement.setInt(1, spele_id);
            statement.setString(2, komanda);
            statement.setInt(3, speletajs_nr);
            statement.setInt(4, laiks);
            statement.setString(5, String.valueOf(veids));
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                else {
                    throw new SQLException("Creating varti failed, no ID obtained.");
                }
            }
        }
        catch (SQLException sqlException)
        {
            sqlException.printStackTrace();
        }
        return -1;
    }

    public static void insertPiespele(int varti_id, String komanda, int speletajs_nr)
    {
        String insertPiespeleSQL = "INSERT INTO Piespeles (varti_id, komanda, speletajs_nr) VALUES (?, ?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertPiespeleSQL)
        )
        {
            statement.setInt(1, varti_id);
            statement.setString(2, komanda);
            statement.setInt(3, speletajs_nr);
            statement.executeUpdate();
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }  
    }

    public static void insertMainas(int spele_id, String komanda, int laiks, int speletajs_uziet, int speletajs_noiet)
    {
        String insertMainasSQL = "INSERT INTO Mainas (spele_id, komanda, laiks, speletajs_uziet, speletajs_noiet) VALUES (?, ?, ?, ?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertMainasSQL)
        )
        {
            statement.setInt(1, spele_id);
            statement.setString(2, komanda);
            statement.setInt(3, laiks);
            statement.setInt(4, speletajs_uziet);
            statement.setInt(5, speletajs_noiet);
            statement.executeUpdate();
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }  
    }

    public static void insertSods(int spele_id, String komanda, int speletajs_nr, int laiks)
    {
        String insertSodsSQL = "INSERT INTO Sodi (spele_id, komanda, speletajs_nr, laiks) VALUES (?, ?, ?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertSodsSQL)
        )
        {
            statement.setInt(1, spele_id);
            statement.setString(2, komanda);
            statement.setInt(3, speletajs_nr);
            statement.setInt(4, laiks);
            statement.executeUpdate();
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }  
    }

    public static void insertPieteiktieSpeletaji(int spele_id, String komanda, int speletajs_nr)
    {
        String insertPieteiktieSpeletajiSQL = "INSERT INTO Pieteiktie_Speletaji (spele_id, komanda, speletajs_nr) VALUES (?, ?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertPieteiktieSpeletajiSQL)
        )
        {
            statement.setInt(1, spele_id);
            statement.setString(2, komanda);
            statement.setInt(3, speletajs_nr);
            statement.executeUpdate();
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }  
    }

    public static void insertPamatsastavs(int spele_id, String komanda, int speletajs_nr)
    {
        String insertPamatsastavsSQL = "INSERT INTO Pamatsastavs (spele_id, komanda, speletajs_nr) VALUES (?, ?, ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(insertPamatsastavsSQL)
        )
        {
            statement.setInt(1, spele_id);
            statement.setString(2, komanda);
            statement.setInt(3, speletajs_nr);
            statement.executeUpdate();
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }  
    }


    public static void main(String args[])
    {
        initDatabase();                           
    } 
}
