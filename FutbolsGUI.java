package futbols;

import javax.swing.*;
import java.awt.*;

import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

public class FutbolsGUI {

    private static GenericTablePanel tablePanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FutbolsGUI::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Futbols");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);

        // CardLayout allows switching between views
        CardLayout cardLayout = new CardLayout();
        JPanel mainPanel = new JPanel(cardLayout);

        // Home screen with buttons
        JPanel homePanel = createHomePanel(mainPanel, cardLayout);

        // Content panels
        tablePanel = new GenericTablePanel(() -> cardLayout.show(mainPanel, "HOME"));

        // Register panels
        mainPanel.add(homePanel, "HOME");
        mainPanel.add(tablePanel, "TABLE");

        frame.add(mainPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void uploadXML() {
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
            boolean empty_database = CreateDatabase.isDatabaseEmpty();
            if (empty_database) {
                CreateDatabase.initDatabase();
            }
            for (File file : fileArray) {
                System.out.println("Selected file: " + file.getAbsolutePath());
                example.readXML(file);

                example.updateDatabase();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static JPanel createHomePanel(JPanel mainPanel, CardLayout layout) {
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));

        JButton btnUploadXML = new JButton("Upload XML");
        JButton btnDelDB = new JButton("Delete database");
        JButton btnRezSpel = new JButton("Rezultatīvākie spēlētāji");
        JButton btnKomStat = new JButton("Turnīra tabula");
        JButton btnSpeletajuStat = new JButton("Spēlētāju statistika");
        JButton btnVartsarguStat = new JButton("Vārtsargu statistika");

        // Placeholder buttons
        btnUploadXML.addActionListener(e -> {
            panel.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            uploadXML();
            panel.setCursor(Cursor.getDefaultCursor());
            JOptionPane.showMessageDialog(panel, "Faili augšupielādēti un apstrādāti.");
        });
        btnDelDB.addActionListener(e -> {
            boolean success = CreateDatabase.deleteDatabase();
            if (success) {
                JOptionPane.showMessageDialog(panel, "Datubāze izdzēsta veiksmīgi.");
            } else {
                JOptionPane.showMessageDialog(panel, "Neizdevās izdzēst datubāzi.");
            }

        });
        btnRezSpel.addActionListener(e -> {
            if (CreateDatabase.isDatabaseEmpty()) {
                JOptionPane.showMessageDialog(panel, "Datubāze ir tukša. Augšupielādējiet spēļu failus.");
                return;
            }
            var rezultativakieSpeletaji = CreateDatabase.getRezultativakieSpeletaji(100);
            var tableModel = new RezSpelTableModel(rezultativakieSpeletaji);
            tablePanel.setModel(tableModel);
            layout.show(mainPanel, "TABLE");
        });
        btnKomStat.addActionListener(e -> {
            if (CreateDatabase.isDatabaseEmpty()) {
                JOptionPane.showMessageDialog(panel, "Datubāze ir tukša. Augšupielādējiet spēļu failus.");
                return;
            }
            var komanduStatistika = CreateDatabase.getKomanduStatistika();
            var tableModel = new KomanduStatistikaTableModel(komanduStatistika);
            tablePanel.setModel(tableModel);
            layout.show(mainPanel, "TABLE");
        });
        btnSpeletajuStat.addActionListener(e -> {
            if (CreateDatabase.isDatabaseEmpty()) {
                JOptionPane.showMessageDialog(panel, "Datubāze ir tukša. Augšupielādējiet spēļu failus.");
                return;
            }
            var speletajuStatistika = CreateDatabase.getSpeletajuStatistika();
            var tableModel = new SpeletajuStatistikaTableModel(speletajuStatistika);
            tablePanel.setModel(tableModel);
            layout.show(mainPanel, "TABLE");
        });
        btnVartsarguStat.addActionListener(e -> {
            if (CreateDatabase.isDatabaseEmpty()) {
                JOptionPane.showMessageDialog(panel, "Datubāze ir tukša. Augšupielādējiet spēļu failus.");
                return;
            }
            var vartsarguStat = CreateDatabase.getVartsarguStatistika();
            var tableModel = new VartsarguStatistikaTableModel(vartsarguStat);
            tablePanel.setModel(tableModel);
            tablePanel.getTable().getColumnModel()
                .getColumn(7)
                .setCellRenderer(new OneDecimalRenderer()); // lai vid_ielaistie_varti būtu ar vienu cip aiz komata
            layout.show(mainPanel, "TABLE");
        });

        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(btnUploadXML);
        panel.add(btnDelDB);
        panel.add(btnRezSpel);
        panel.add(btnKomStat);
        panel.add(btnSpeletajuStat);
        panel.add(btnVartsarguStat);

        return panel;
    }
}
