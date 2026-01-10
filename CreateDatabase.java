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
import java.util.Optional;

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

    public static List<SpeletajaStatistikasRezultats> getSpeletajuStatistika() {
        // atgriez | spele_id | komanda | vards| uzvards | speletajs_nr | bija_pamatsastava | mainas_laiks | uzgaja | pedeja_soda_laiks | sodu_skaits |pedejie_varti|
        String speletajaSpelesStatistikaSQL = 
            "select  " +
            "    piet.spele_id,  " +
            "    piet.komanda,  " +
            "    Speletaji.vards, " +
            "    Speletaji.uzvards, " +
            "    piet.speletajs_nr,  " +
            "    not isnull(pam.id) as bija_pamatsastava,  " +
            "    m.laiks as mainas_laiks,  " +
            "    (m.speletajs_uziet = piet.speletajs_nr) as uzgaja, " +
            "    max(Sodi.laiks) as pedeja_soda_laiks, " +
            "    count(distinct Sodi.id) as sodu_skaits, " +
            "    max(v.laiks) as pedejie_varti  " +
            "from Pieteiktie_Speletaji piet  " +
            "join Speletaji on Speletaji.komanda = piet.komanda and Speletaji.numurs = piet.speletajs_nr " +
            "left join Pamatsastavs pam  " +
            "    on pam.spele_id = piet.spele_id and pam.komanda = piet.komanda and pam.speletajs_nr = piet.speletajs_nr  " +
            "left join Mainas m  " +
            "    on m.spele_id = piet.spele_id and m.komanda = piet.komanda and (m.speletajs_uziet = piet.speletajs_nr or m.speletajs_noiet = piet.speletajs_nr) " +
            "left join Sodi  " +
            "    on Sodi.spele_id = piet.spele_id and Sodi.komanda = piet.komanda and Sodi.speletajs_nr = piet.speletajs_nr " +
            "left join Varti v on v.spele_id = piet.spele_id " +
            "group by piet.spele_id, piet.komanda, piet.speletajs_nr, bija_pamatsastava, mainas_laiks, uzgaja " +
            "order by piet.komanda, piet.speletajs_nr, mainas_laiks";

        List<SpeletajaStatistikasRezultats> speletajuStatistika = new ArrayList<>();
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(speletajaSpelesStatistikaSQL)
        )
        {
            ResultSet resultSet = statement.executeQuery();
            SpeletajaStatistikasRezultats speletajaIeraksts = new SpeletajaStatistikasRezultats();
            speletajaIeraksts.komanda = null;
            while (resultSet.next()) {
                // System.out.println("Jauna rinda");
                // int spele_id = resultSet.getInt("spele_id");
                String komanda = resultSet.getString("komanda");
                String vards = resultSet.getString("vards");
                String uzvards = resultSet.getString("uzvards");
                int speletajs_nr = resultSet.getInt("speletajs_nr");
                boolean bija_pamatsastava = resultSet.getBoolean("bija_pamatsastava");

                // pārbauda vai šim spēlētājam jau ir ieraksts tabulā
                Optional<SpeletajaStatistikasRezultats> esoss_ierakts = 
                    speletajuStatistika.stream()
                        .filter(e -> e.komanda.equals(komanda) && e.speletajs_nr == speletajs_nr)
                        .findFirst();
                boolean jauns_speletajs = !esoss_ierakts.isPresent();
                if (jauns_speletajs) {
                    speletajaIeraksts = new SpeletajaStatistikasRezultats();
                    speletajaIeraksts.komanda = komanda;
                    speletajaIeraksts.vards = vards;
                    speletajaIeraksts.uzvards = uzvards;
                    speletajaIeraksts.speletajs_nr = speletajs_nr;
                }
                else {
                    // jau ir ieraksts, turpinam to pildīt
                    speletajaIeraksts = esoss_ierakts.get();
                }

                int pedejie_varti = resultSet.getInt("pedejie_varti");
                int speles_laiks = (pedejie_varti > 3600) ? pedejie_varti : 3600;
                int speletaja_speles_laiks = 0;
                if (bija_pamatsastava) {
                    speletaja_speles_laiks = speles_laiks;
                }
                // sql vaicājumā rindas ir sakārtotas pēc mainas_laiks, tāpēc
                // rezultāti būs korekti arī, ja vienā spēlē vienu spēlētāju
                // vairākas reizes uzved/noņem no laukuma
                boolean uzgaja = false;
                Integer mainas_laiks = resultSet.getObject("mainas_laiks", Integer.class);
                if (!resultSet.wasNull()) {
                    uzgaja = resultSet.getBoolean("uzgaja");
                    if (uzgaja) {
                        speletaja_speles_laiks += (speles_laiks - mainas_laiks);
                    }
                    else {
                        speletaja_speles_laiks -= (speles_laiks - mainas_laiks);
                    }
                }

                int sodu_skaits = resultSet.getInt("sodu_skaits");
                int pedeja_soda_laiks = -1;
                int dzeltenas_kartites = 0;
                int sarkanas_kartites = 0;
                if (sodu_skaits >= 1) {
                    dzeltenas_kartites += 1;
                }
                if (sodu_skaits >= 2) {
                    // dabūta sarkanā, jābeidz spēli
                    pedeja_soda_laiks = resultSet.getInt("pedeja_soda_laiks");
                    speletaja_speles_laiks -= (speles_laiks - pedeja_soda_laiks);
                    sarkanas_kartites += 1;
                }

                // aizpildam datus ar aprēķinātajām vērtībām
                speletajaIeraksts.minutes_uz_laukuma += speletaja_speles_laiks / 60;
                speletajaIeraksts.dzeltenas_kartites += dzeltenas_kartites;
                speletajaIeraksts.sarkanas_kartites += sarkanas_kartites;
                if (speletaja_speles_laiks > 0) {
                    speletajaIeraksts.spelu_skaits += 1;
                }
                if (bija_pamatsastava) {
                    speletajaIeraksts.spelu_skaits_pamatsastava += 1;
                }
                // ievietojam šo atjaunoto ierakstu esošā vietā
                speletajuStatistika.removeIf(e -> e.komanda.equals(komanda) && e.speletajs_nr == speletajs_nr);
                speletajuStatistika.add(speletajaIeraksts);
            }
        }
        catch (SQLException sqlException)
        {
            sqlException.printStackTrace();
        }

        // pirms atgriežam rezultātu, vēl jāaizpilda spēlētāju vārti un piespēles
        for (SpeletajaStatistikasRezultats speletajs : speletajuStatistika) {
            speletajs.varti = speletajaVarti(speletajs.komanda, speletajs.speletajs_nr);
            speletajs.piespeles = speletajaPiespeles(speletajs.komanda, speletajs.speletajs_nr);
        }

        return speletajuStatistika;
    }

    public static List<VartsargaStatistikasRezultats> getVartsarguStatistika() {
        // atgriež ierkatu priekš katras speles, vartsarga, pretinieku vartiem
        // pec tam pec mainas laika var noteikt, vai sis vartsargs ielaida vartus
        // | spele_id | komanda      | vards    | uzvards  | speletajs_nr | bija_pamatsastava | mainas_laiks | uzgaja | pretinieku_vartu_laiks |
        String vartsarguStatistikaSQL =
            "select   " +
            "    piet.spele_id,   " +
            "    piet.komanda,   " +
            "    Speletaji.vards,  " +
            "    Speletaji.uzvards,  " +
            "    piet.speletajs_nr,   " +
            "    not isnull(pam.id) as bija_pamatsastava,   " +
            "    ifnull(m.laiks, -1) as mainas_laiks,   " +
            "    (m.speletajs_uziet = piet.speletajs_nr) as uzgaja,  " +
            "    v.laiks as pretinieku_vartu_laiks " +
            "from Pieteiktie_Speletaji piet   " +
            "join Speletaji on Speletaji.komanda = piet.komanda and Speletaji.numurs = piet.speletajs_nr  " +
            "left join Pamatsastavs pam   " +
            "    on pam.spele_id = piet.spele_id and pam.komanda = piet.komanda and pam.speletajs_nr = piet.speletajs_nr   " +
            "left join Mainas m   " +
            "    on m.spele_id = piet.spele_id and m.komanda = piet.komanda and (m.speletajs_uziet = piet.speletajs_nr or m.speletajs_noiet = piet.speletajs_nr)  " +
            "join Varti v on v.spele_id = piet.spele_id and v.komanda <> piet.komanda " +
            "where Speletaji.loma = 'V' " +
            "group by piet.spele_id, piet.komanda, piet.speletajs_nr, bija_pamatsastava, mainas_laiks, uzgaja, pretinieku_vartu_laiks  " +
            "order by piet.komanda, piet.speletajs_nr, piet.spele_id, pretinieku_vartu_laiks ";
        List<VartsargaStatistikasRezultats> vartsarguStatistika = new ArrayList<>();
        try (
            Connection connection = DriverManager.getConnection(DATABASE_URL + "FUTBOLS", "arnis", "arnis");
            PreparedStatement statement = connection.prepareStatement(vartsarguStatistikaSQL)
        )
        {
            ResultSet resultSet = statement.executeQuery();
            VartsargaStatistikasRezultats vartsargaIeraksts = new VartsargaStatistikasRezultats();
            vartsargaIeraksts.komanda = null;
            while (resultSet.next()) {
                String komanda = resultSet.getString("komanda");
                String vards = resultSet.getString("vards");
                String uzvards = resultSet.getString("uzvards");
                int speletajs_nr = resultSet.getInt("speletajs_nr");
                // pārbauda vai šim spēlētājam jau ir ieraksts tabulā
                Optional<VartsargaStatistikasRezultats> esoss_ierakts = 
                    vartsarguStatistika.stream()
                        .filter(e -> e.komanda.equals(komanda) && e.speletajs_nr == speletajs_nr)
                        .findFirst();
                boolean jauns_speletajs = !esoss_ierakts.isPresent();
                if (jauns_speletajs) {
                    vartsargaIeraksts = new VartsargaStatistikasRezultats();
                    vartsargaIeraksts.komanda = komanda;
                    vartsargaIeraksts.vards = vards;
                    vartsargaIeraksts.uzvards = uzvards;
                    vartsargaIeraksts.speletajs_nr = speletajs_nr;
                }
                else {
                    // jau ir ieraksts, turpinam to pildīt
                    vartsargaIeraksts = esoss_ierakts.get();
                }

                boolean bija_pamatsastava = resultSet.getBoolean("bija_pamatsastava");
                int mainas_laiks = resultSet.getInt("mainas_laiks");
                if (mainas_laiks == -1) {
                    // nav maiņas
                    // vārti skaitās, ja bija pamatsastāvā, citādi vārtsargs nebija spēlē
                    if (bija_pamatsastava) {
                        vartsargaIeraksts.ielaistie_varti += 1;
                    }
                }
                else {
                    // ir maiņa
                    int pretinieku_vartu_laiks = resultSet.getInt("pretinieku_vartu_laiks");
                    boolean uzgaja = resultSet.getBoolean("uzgaja");
                    if (bija_pamatsastava && !uzgaja) {
                        if (mainas_laiks > pretinieku_vartu_laiks) {
                            vartsargaIeraksts.ielaistie_varti += 1;
                        }
                    }
                    else {
                        if (uzgaja && mainas_laiks <= pretinieku_vartu_laiks) {
                            vartsargaIeraksts.ielaistie_varti += 1;
                        }
                    }
                }

                // pievienojam atjaunoto ierakstu
                vartsarguStatistika.removeIf(e -> e.komanda.equals(komanda) && e.speletajs_nr == speletajs_nr);
                vartsarguStatistika.add(vartsargaIeraksts);
            }

        }
        catch (SQLException sqlException)
        {
            sqlException.printStackTrace();
        }

        // vēl jāpievieno nospēlētās spēles un vidēji spēlē ielaistie vārti
        List<SpeletajaStatistikasRezultats> speletajuStatistika = getSpeletajuStatistika();
        for (SpeletajaStatistikasRezultats speletajs : speletajuStatistika) {
            // atrodam šo vārtsargu vartsarguStatistika sarakstā
            for (VartsargaStatistikasRezultats vartsargs : vartsarguStatistika) {
                if (vartsargs.komanda.equals(speletajs.komanda) && vartsargs.speletajs_nr == speletajs.speletajs_nr) {
                    vartsargs.spelu_skaits = speletajs.spelu_skaits;
                    vartsargs.videji_ielaistie_varti = (vartsargs.spelu_skaits > 0) ? 
                        (double)vartsargs.ielaistie_varti / vartsargs.spelu_skaits : 0.0;
                    break;
                }
            }
        }

        // sort by vid_ielaistie_varti
        vartsarguStatistika.sort((a, b) -> Double.compare(a.videji_ielaistie_varti, b.videji_ielaistie_varti));

        return vartsarguStatistika;
    }


    public static void main(String args[])
    {
        System.out.println("In CreateDatabase main()");
        initDatabase();
    } 
}
