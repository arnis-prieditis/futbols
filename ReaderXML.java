package futbols;

import java.util.*;
import java.io.*;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import javax.xml.transform.*; // For transforming a DOM tree to an XML file.


class ReaderXML {

    public Element root;

    private DocumentBuilder db;

    /** Construct instance and initialize DocumentBuilder. */
    public ReaderXML() {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        try {
            db = dbf.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            e.printStackTrace();
        }
    }

    /** Read XML from input stream, construct Document (i.e. XML node
     *  tree) in memory, and process nodes.
     */
    private void readXML(File in) {
        try {
            Document doc = db.parse(in);

            // System.out.println("\nHere's the Document tree I just read:");
            // printDocument(doc);

            // Get the root element
            root = doc.getDocumentElement();
            // teamsList = root.getElementsByTagName(KOMANDA);
            // Element teamElement = (Element) teamsList.item(0);
            // Element pieteiktieSpeletajiElement = (Element) teamElement.getElementsByTagName("Speletaji").item(0);
            // teamPlayerList1  = pieteiktieSpeletajiElement.getElementsByTagName(SPELETAJS);
            
            // teamElement = (Element) teamsList.item(1);
            // pieteiktieSpeletajiElement = (Element) teamElement.getElementsByTagName("Speletaji").item(0);
            // teamPlayerList2  = pieteiktieSpeletajiElement.getElementsByTagName(SPELETAJS);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int parseTime(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    private void updateDatabase() {
        NodeList teamsList = root.getElementsByTagName("Komanda");

        // Dabūnam komandu nosaukumus, lai varētu pievienot spēli
        Element komanda1 = (Element) teamsList.item(0);
        String team1Name = komanda1.getAttribute("Nosaukums");
        CreateDatabase.insertKomanda(team1Name);
        
        Element komanda2 = (Element) teamsList.item(1);
        String team2Name = komanda2.getAttribute("Nosaukums");
        CreateDatabase.insertKomanda(team2Name);

        // Pievienojam tiesnešus
        int [] tiesnesuId = new int[3];
        NodeList tiesnesi = root.getElementsByTagName("T");
        for (int i = 0; i < tiesnesi.getLength(); i++) {
            Element t = (Element) tiesnesi.item(i);
            int tiesnesa_id = CreateDatabase.insertTiesnesis(
                t.getAttribute("Vards"),
                t.getAttribute("Uzvards"));
            tiesnesuId[i] = tiesnesa_id;
        }
        NodeList vt = root.getElementsByTagName("VT");
        if (vt.getLength() > 0) { // varēja arī bez pārbaudes
            Element t = (Element) vt.item(0);
            int tiesnesa_id = CreateDatabase.insertTiesnesis(
                t.getAttribute("Vards"),
                t.getAttribute("Uzvards"));
            tiesnesuId[2] = tiesnesa_id;
        }

        for (int i = 0; i < tiesnesuId.length; i++) {
            System.out.println("Tiesnesis " + (i+1) + " ID = " + tiesnesuId[i]);
        }

        // Pievienojam spēli
        // Element spele = (Element) root.getElementsByTagName("Spele").item(0);
        String datums = root.getAttribute("Laiks").replace('/', '-');
        String vieta = root.getAttribute("Vieta");
        Integer skatitaji = Integer.parseInt(root.getAttribute("Skatitaji"));
        int speleId = CreateDatabase.insertSpele(
            datums,
            vieta,
            skatitaji,
            team1Name,
            team2Name,
            tiesnesuId[2],
            tiesnesuId[0],
            tiesnesuId[1]);
        if (speleId == -1) {
            // spēle jau ir datubāzē, vai arī pievienošana neizdevās
            return;
        }

        // Priekš katra komandas pievienojam spēlētājus, , pieteiktos, pamatsastāvu
        // un maiņas, sodus, vārtus
        for (int i = 0; i < teamsList.getLength(); i++) {
            Element komanda = (Element) teamsList.item(i);
            String teamName = komanda.getAttribute("Nosaukums");
            System.out.println("Team = " + teamName);
            
            Element pieteiktieSpeletajiElement = (Element) komanda.getElementsByTagName("Speletaji").item(0);
            NodeList pieteiktieSpeletajiList  = pieteiktieSpeletajiElement.getElementsByTagName("Speletajs");

            for (int j = 0; j < pieteiktieSpeletajiList.getLength(); j++) {
                Element speletajs = (Element) pieteiktieSpeletajiList.item(j);
                // System.out.println("     "+ speletajs.getAttribute("Vards")+" "+
                //                             speletajs.getAttribute("Uzvards")+":"+
                //                             speletajs.getAttribute("Nr"));
                CreateDatabase.insertSpeletajs(
                    speletajs.getAttribute("Vards"), 
                    speletajs.getAttribute("Uzvards"), 
                    Integer.parseInt(speletajs.getAttribute("Nr")), 
                    teamName,
                    speletajs.getAttribute("Loma").charAt(0));
                CreateDatabase.insertPieteiktieSpeletaji(
                    speleId,
                    teamName,
                    Integer.parseInt(speletajs.getAttribute("Nr")));
            }

            Element pamatsastavsElement = (Element) komanda.getElementsByTagName("Pamatsastavs").item(0);
            NodeList pamatsastavs = pamatsastavsElement.getElementsByTagName("Speletajs");
            for (int j = 0; j < pamatsastavs.getLength(); j++) {
                Element speletajs = (Element) pamatsastavs.item(j);
                CreateDatabase.insertPamatsastavs(
                    speleId,
                    teamName,
                    Integer.parseInt(speletajs.getAttribute("Nr")));
            }

            Element mainasElement = (Element) komanda.getElementsByTagName("Mainas").item(0);
            NodeList mainas = mainasElement.getElementsByTagName("Maina");
            for (int j = 0; j < mainas.getLength(); j++) {
                Element maina = (Element) mainas.item(j);
                CreateDatabase.insertMainas(
                    speleId,
                    teamName,
                    parseTime(maina.getAttribute("Laiks")),
                    Integer.parseInt(maina.getAttribute("Nr2")), // uziet
                    Integer.parseInt(maina.getAttribute("Nr1")));// noiet
            }

            // Sodi
            Element sodiElement = (Element) komanda.getElementsByTagName("Sodi").item(0);
            NodeList sodi = sodiElement.getElementsByTagName("Sods");
            for (int j = 0; j < sodi.getLength(); j++) {
                Element sods = (Element) sodi.item(j);
                CreateDatabase.insertSods(
                    speleId,
                    teamName,
                    Integer.parseInt(sods.getAttribute("Nr")),
                    parseTime(sods.getAttribute("Laiks")));
            }

            // Vārti
            Element vartiElement = (Element) komanda.getElementsByTagName("Varti").item(0);
            NodeList varti = vartiElement.getElementsByTagName("VG");
            for (int j = 0; j < varti.getLength(); j++) {
                Element vgs = (Element) varti.item(j);
                int vartu_id = CreateDatabase.insertVarti(
                    speleId,
                    teamName,
                    Integer.parseInt(vgs.getAttribute("Nr")),
                    parseTime(vgs.getAttribute("Laiks")),
                    vgs.getAttribute("Sitiens").charAt(0));
                
                // Un piespēles
                NodeList piespeles = vgs.getElementsByTagName("P");
                for (int k = 0; k < piespeles.getLength(); k++) {
                    Element p = (Element) piespeles.item(k);
                    CreateDatabase.insertPiespele(
                        vartu_id,
                        teamName,
                        Integer.parseInt(p.getAttribute("Nr")));
                }
            }
        }
    }


    /** Test by running "java DOMExample <xmlfile>" */
    public static void main (String[] args) {

    	try {
            ReaderXML example = new ReaderXML();
            
			File f = new File(new File("../XMLFirstRound/").getCanonicalPath());
			// load xml file ...
			JFileChooser chooser = new JFileChooser();
		    FileNameExtensionFilter filter = new FileNameExtensionFilter("xml files", "xml", "XML");
		    chooser.setFileFilter(filter);
		    chooser.setMultiSelectionEnabled(true);
		    chooser.setCurrentDirectory(f);
		    
		    int returnVal = chooser.showOpenDialog(null);
		    if ( returnVal != JFileChooser.APPROVE_OPTION ) return;
            File[] fileArray = chooser.getSelectedFiles();
            CreateDatabase dbCreator = new CreateDatabase();
            dbCreator.initDatabase();
            for (File file : fileArray) {
                System.out.println("Selected file: " + file.getAbsolutePath());
                example.readXML(file);
                // System.out.println("\nFinished parsing input.  Got the following elements:");

                example.updateDatabase();
            }

            // Tad pameginam dabut kaut kadu statistiku
            Map<String, KomandasStatistikasRezultati> statistikaMap = CreateDatabase.getKomanduStatistika();
            List<Map.Entry<String, KomandasStatistikasRezultati>> sortedKomanduStatistika =
                sortByPunkti(statistikaMap);
            System.out.println("\nKomandu statistika:");
            for (Map.Entry<String, KomandasStatistikasRezultati> entry : sortedKomanduStatistika) {
                String komanda = entry.getKey();
                KomandasStatistikasRezultati stats = entry.getValue();
                System.out.printf("%-15s %2d punkti (%2d - %2d pamatl, %2d - %2d papildl)  Varti: %2d - %2d\n",
                    komanda,
                    stats.punkti,
                    stats.uzvaras_pamatlaika,
                    stats.zaudejumi_pamatlaika,
                    stats.uzvaras_papildlaika,
                    stats.zaudejumi_papildlaika,
                    stats.iegutie_varti,
                    stats.zaudetie_varti);
            }            

            System.out.println("\nRezultatīvākie spēlētāji:");
            CreateDatabase.getRezultativakieSpeletaji(100);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // funkcija, lai sakārtotu komandas pēc punktiem
    public static List<Map.Entry<String, KomandasStatistikasRezultati>>
    sortByPunkti(Map<String, KomandasStatistikasRezultati> map) {

        List<Map.Entry<String, KomandasStatistikasRezultati>> list =
                new ArrayList<>(map.entrySet());

        list.sort((e1, e2) ->
                Integer.compare(e2.getValue().punkti, e1.getValue().punkti));

        return list;
    }

    // The remaining methods just enable tree printing.
    // They are not especially instructive to read.

    private String nodeToString(Node node, int indentLevel) {
        StringBuffer buf = new StringBuffer("\n");
        for (int i = 0; i < indentLevel; i++)
            buf.append("    ");
        if (node.hasChildNodes()) {
            buf.append("(" + nodeLabel(node));

            NodeList kids = node.getChildNodes();
            for (int i = 0; i < kids.getLength(); i++) {
                buf.append(" " + nodeToString(kids.item(i), indentLevel + 1));
            }
            buf.append(")");
        } else {
            buf.append(nodeLabel(node));
        }
        return buf.toString();
    }

    // An array of names for DOM node-types
    // (Array indexes = nodeType() values.)
    static final String[] typeName = {
        "none",
        "Element",
        "Attr",
        "Text",
        "CDATA",
        "EntityRef",
        "Entity",
        "ProcInstr",
        "Comment",
        "Document",
        "DocType",
        "DocFragment",
        "Notation",
    };

    private String nodeLabel(Node node) {
        short typeCode = node.getNodeType();
        String type = typeName[typeCode];
        String name = node.getNodeName();
        String value = node.getNodeValue();
        if (value != null) value = value.trim();
        return type +
            " \"" + name +
            (((typeCode != Node.TEXT_NODE &&
               typeCode != Node.COMMENT_NODE) ||
              value.equals("") || value.equals("null")) ?
             "" :
             "\", value=\"" + value) +
            "\"";
    }

    public void printDocument(Document doc) {
        System.out.println(nodeToString(doc, 0));
    }

}
