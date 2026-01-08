package futbols;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.sql.SQLIntegrityConstraintViolationException;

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

    public static boolean isDatabaseEmpty() {
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL, "arnis", "arnis");
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SHOW DATABASES LIKE 'FUTBOLS'")
        )
        {
            if (resultSet.next()) {
                return false; // database exists
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }  
        return true; // database does not exist
    }
    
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

    public static boolean deleteDatabase()
    {
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL, "arnis", "arnis");
            Statement statement = connection.createStatement()
        )
        {
            statement.executeUpdate("DROP DATABASE IF EXISTS FUTBOLS");
            System.out.println("Database deleted successfully.");
        }
        catch (SQLException sqlException)
        {
            sqlException.printStackTrace();
            return false;
        }
        return true;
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
        catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Komanda " + nosaukums + " jau eksistē datubāzē.");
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
        catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Spēlētājs " + vards + " " + uzvards + " " + numurs + " " + komanda + " jau eksistē datubāzē.");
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
        catch (SQLIntegrityConstraintViolationException e) {
            // tiesnesis jau eksistē datbāzē, atgriežam viņa esošo ID
            return getTiesnesaId(vards, uzvards);
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }
        return -1;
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
        catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Spēle starp " + komanda1 + " un " + komanda2 + " datumā " + datums + " jau eksistē datubāzē.");
            return -1;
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
                    throw new SQLException("Neizdevās pievienot vārtus, ID nedabūjām");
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

    public static int speletajaVarti(String komanda, int speletajs_nr) {
        String speletajaVartiSQL = 
            "SELECT COUNT(*) AS varti " +
            "FROM Varti " +
            "WHERE komanda = ? AND speletajs_nr = ?";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(speletajaVartiSQL)
        )
        {
            statement.setString(1, komanda);
            statement.setInt(2, speletajs_nr);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("varti");
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }
        return 0;
    }

    public static int speletajaPiespeles(String komanda, int speletajs_nr) {
        String speletajaPiespelesSQL = 
            "SELECT COUNT(*) AS piespeles " +
            "FROM Piespeles " +
            "WHERE komanda = ? AND speletajs_nr = ?";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(speletajaPiespelesSQL)
        )
        {
            statement.setString(1, komanda);
            statement.setInt(2, speletajs_nr);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("piespeles");
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }
        return 0;
    }

    // komandasVarti() un komandasZaudetieVarti() beigās nevajag, jo šos
    // rezultātusjau  dabū no getKomanduStatistika()
    public static int komandasVarti(String komanda) {
        String komandasVartiSQL = 
            "SELECT COUNT(*) AS varti " +
            "FROM Varti " +
            "WHERE komanda = ?";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(komandasVartiSQL)
        )
        {
            statement.setString(1, komanda);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("varti");
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }
        return 0;
    }

    public static int komandasZaudetieVarti(String komanda) {
        String komandasZaudetieVartiSQL = 
            "SELECT COUNT(*) AS varti " +
            "FROM Varti " +
            "JOIN Speles ON Speles.id = Varti.spele_id" +
            "WHERE Varti.komanda <> ? AND (Speles.komanda1 = ? OR Speles.komanda2 = ?)";
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(komandasZaudetieVartiSQL)
        )
        {
            statement.setString(1, komanda);
            statement.setString(2, komanda);
            statement.setString(3, komanda);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("varti");
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }
        return 0;
    }

    public static List<KomandasStatistikasRezultats> getKomanduStatistika() {
        String komanduStatistikaSQL = 
            "SELECT " +
            "    k.nosaukums AS komanda, " +
            "    s.id        AS speles_id, " +
            "    SUM(CASE " +
            "        WHEN v.komanda = k.nosaukums THEN 1 " +
            "        ELSE 0 " +
            "    END) AS iesistie_varti, " +
            "    SUM(CASE " +
            "        WHEN v.komanda <> k.nosaukums THEN 1 " +
            "        ELSE 0 " +
            "    END) AS ielaistie_varti, " +
            "    (MAX(v.laiks) > 3600) as bija_papildlaiks " +
            "FROM Komandas k " +
            "JOIN Speles s ON (s.komanda1 = k.nosaukums OR s.komanda2 = k.nosaukums) " +
            "LEFT JOIN Varti v ON v.spele_id = s.id " +
            "GROUP BY s.id, k.nosaukums ";
        // Atgriež tabulu | komanda      | speles_id | iesistie_varti | ielaistie_varti | bija_papildlaiks |
        Map<String, KomandasStatistikasRezultats> statistikaMap = new HashMap<>();
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(komanduStatistikaSQL)
        )
        {
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                String komanda = resultSet.getString("komanda");
                int iesistie_varti = resultSet.getInt("iesistie_varti");
                int ielaistie_varti = resultSet.getInt("ielaistie_varti");
                boolean bija_papildlaiks = resultSet.getBoolean("bija_papildlaiks");

                KomandasStatistikasRezultats komandasRez = new KomandasStatistikasRezultats();
                komandasRez.komanda = komanda;
                if (statistikaMap.containsKey(komanda)) {
                    komandasRez = statistikaMap.get(komanda);
                }
                komandasRez.iegutie_varti += iesistie_varti;
                komandasRez.zaudetie_varti += ielaistie_varti;
                if (iesistie_varti > ielaistie_varti) {
                    if (bija_papildlaiks) {
                        komandasRez.uzvaras_papildlaika += 1;
                        komandasRez.punkti += 3;
                    } else {
                        komandasRez.uzvaras_pamatlaika += 1;
                        komandasRez.punkti += 5;
                    }
                } else if (iesistie_varti < ielaistie_varti) {
                    if (bija_papildlaiks) {
                        komandasRez.zaudejumi_papildlaika += 1;
                        komandasRez.punkti += 2;
                    } else {
                        komandasRez.zaudejumi_pamatlaika += 1;
                        komandasRez.punkti += 1;
                    }
                }
                
                statistikaMap.put(komanda, komandasRez);
            }
        }
        catch (SQLException sqlException)                                
        {                                                                  
            sqlException.printStackTrace();
        }

        List<KomandasStatistikasRezultats> statistikaList = new ArrayList<>(statistikaMap.values());
        statistikaList.sort((a, b) -> Integer.compare(b.punkti, a.punkti));

        return statistikaList;
    }
    
    public static List<RezultativakieSpeletajiRezultats> getRezultativakieSpeletaji(int topN) {
        String rezultativakieSpeletajiSQL = 
        "select s.vards, s.uzvards, s.komanda, count(distinct v.id) as varti, count(distinct p.id) as piespeles  " +
        "from Speletaji s " +
        "left join Varti v on v.komanda = s.komanda and v.speletajs_nr = s.numurs   " +
        "left join Piespeles p on p.komanda = s.komanda and p.speletajs_nr = s.numurs   " +
        "group by s.vards, s.uzvards , s.komanda   " +
        "order by varti desc, piespeles desc " +
        "limit ? ";

        List<RezultativakieSpeletajiRezultats> rezultativakieSpeletaji = new ArrayList<>();
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(rezultativakieSpeletajiSQL)
        )
        {
            statement.setInt(1, topN);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                RezultativakieSpeletajiRezultats speletajaIeraksts = new RezultativakieSpeletajiRezultats();
                speletajaIeraksts.vards = resultSet.getString("vards");
                speletajaIeraksts.uzvards = resultSet.getString("uzvards");
                speletajaIeraksts.komanda = resultSet.getString("komanda");
                speletajaIeraksts.varti = resultSet.getInt("varti");
                speletajaIeraksts.piespeles = resultSet.getInt("piespeles");
                rezultativakieSpeletaji.add(speletajaIeraksts);
            }
        }
        catch (SQLException sqlException)
        {
            sqlException.printStackTrace();
        }
        return rezultativakieSpeletaji;
    }


    public static void main(String args[])
    {
        System.out.println("In CreateDatabase main()");
        initDatabase();
    } 
}
