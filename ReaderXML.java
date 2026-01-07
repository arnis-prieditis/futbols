package futbols;

import java.util.*;
import java.io.*;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import javax.xml.transform.*; // For transforming a DOM tree to an XML file.


class ReaderXML {

    /** XML tag strings */
    public final String SPELE = "Spele";
    public final String KOMANDA = "Komanda";
    public final String SPELETAJS = "Speletajs";

    public NodeList teamsList;
    public NodeList teamPlayerList1;
    public NodeList teamPlayerList2;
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

            System.out.println("\nHere's the Document tree I just read:");
            // printDocument(doc);

            // Get the root element
            root = doc.getDocumentElement();
            teamsList = root.getElementsByTagName(KOMANDA);
            Element teamElement = (Element) teamsList.item(0);
            Element pieteiktieSpeletajiElement = (Element) teamElement.getElementsByTagName("Speletaji").item(0);
            teamPlayerList1  = pieteiktieSpeletajiElement.getElementsByTagName(SPELETAJS);
            
            teamElement = (Element) teamsList.item(1);
            pieteiktieSpeletajiElement = (Element) teamElement.getElementsByTagName("Speletaji").item(0);
            teamPlayerList2  = pieteiktieSpeletajiElement.getElementsByTagName(SPELETAJS);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }


    /** Test by running "java DOMExample <xmlfile>" */
    public static void main (String[] args) {

    	try {
            ReaderXML example = new ReaderXML();
            
			File f = new File(new File(".").getCanonicalPath());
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
                System.out.println("\nFinished parsing input.  Got the following elements:");
    
                Element tmpElement = (Element) example.teamsList.item(0);
                System.out.println("Team1 = "+tmpElement.getAttribute("Nosaukums"));
                dbCreator.insertKomanda(tmpElement.getAttribute("Nosaukums"));
                for (int i = 0; i < example.teamPlayerList1.getLength(); i++) {
                    tmpElement = (Element) example.teamPlayerList1.item(i);
                    System.out.println("     "+tmpElement.getAttribute("Vards")+" "+tmpElement.getAttribute("Uzvards")+":"+tmpElement.getAttribute("Nr"));
                    dbCreator.insertSpeletajs(
                        tmpElement.getAttribute("Vards"), 
                        tmpElement.getAttribute("Uzvards"), 
                        Integer.parseInt(tmpElement.getAttribute("Nr")), 
                        tmpElement.getAttribute("Loma"), 
                        tmpElement.getAttribute("Nosaukums"));
                }
                
                tmpElement = (Element) example.teamsList.item(1);
                System.out.println("Team2 = "+tmpElement.getAttribute("Nosaukums"));
                dbCreator.insertKomanda(tmpElement.getAttribute("Nosaukums"));
                for (int i = 0; i < example.teamPlayerList2.getLength(); i++) {
                    tmpElement = (Element) example.teamPlayerList2.item(i);
                    System.out.println("     "+tmpElement.getAttribute("Vards")+" "+tmpElement.getAttribute("Uzvards")+":"+tmpElement.getAttribute("Nr"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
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
