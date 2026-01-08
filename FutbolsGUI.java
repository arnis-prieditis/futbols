package futbols;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.plaf.FontUIResource;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

public class FutbolsGUI {

    private static final String HOME = "HOME";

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
        JPanel textPanel = createTextPanel(mainPanel, cardLayout, "This is some text content.");
        JPanel tablePanel = createTablePanel(mainPanel, cardLayout);

        // Register panels
        mainPanel.add(homePanel, HOME);
        mainPanel.add(textPanel, "TEXT");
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
                // System.out.println("\nFinished parsing input.  Got the following elements:");

                example.updateDatabase();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------ HOME PANEL ------------------

    private static JPanel createHomePanel(JPanel mainPanel, CardLayout layout) {
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));

        JButton btn1 = new JButton("Show Text");
        JButton btn2 = new JButton("Show Table");
        JButton btn3 = new JButton("Upload XML");
        JButton btn4 = new JButton("Delete database");
        JButton btn5 = new JButton("Button 5");

        btn1.addActionListener(e -> layout.show(mainPanel, "TEXT"));
        btn2.addActionListener(e -> layout.show(mainPanel, "TABLE"));

        // Placeholder buttons
        btn3.addActionListener(e -> {
            panel.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            uploadXML();
            panel.setCursor(Cursor.getDefaultCursor());
            JOptionPane.showMessageDialog(panel, "Faili augšupielādēti un apstrādāti.");
        });
        btn4.addActionListener(e -> {
            boolean success = CreateDatabase.deleteDatabase();
            if (success) {
                JOptionPane.showMessageDialog(panel, "Datubāze izdzēsta veiksmīgi.");
            } else {
                JOptionPane.showMessageDialog(panel, "Neizdevās izdzēst datubāzi.");
            }

        });
        btn5.addActionListener(e ->
                JOptionPane.showMessageDialog(panel, "Attach your function here"));

        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(btn1);
        panel.add(btn2);
        panel.add(btn3);
        panel.add(btn4);
        panel.add(btn5);

        return panel;
    }

    // ------------------ TEXT PANEL ------------------

    private static JPanel createTextPanel(JPanel mainPanel, CardLayout layout, String text) {
        JPanel panel = new JPanel(new BorderLayout());

        JTextArea textArea = new JTextArea(text);
        textArea.setEditable(false);

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> layout.show(mainPanel, HOME));

        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        panel.add(backButton, BorderLayout.SOUTH);

        return panel;
    }

    // ------------------ TABLE PANEL ------------------

    private static JPanel createTablePanel(JPanel mainPanel, CardLayout layout) {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Name", "Value"};
        Object[][] data = {
                {1, "Alpha", 100},
                {2, "Beta", 200},
                {3, "Gamma", 300}
        };

        JTable table = new JTable(new DefaultTableModel(data, columns));

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> layout.show(mainPanel, HOME));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(backButton, BorderLayout.SOUTH);

        return panel;
    }
}
