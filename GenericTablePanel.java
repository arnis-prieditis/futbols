package futbols;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;

public class GenericTablePanel extends JPanel {

    private final JTable table;
    private final JButton backButton;

    public GenericTablePanel(Runnable onBack) {
        setLayout(new BorderLayout());

        table = new JTable();
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);

        backButton = new JButton("Atpakaļ");
        backButton.addActionListener(e -> onBack.run());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(backButton, BorderLayout.SOUTH);
    }

    public void setModel(TableModel model) {
        table.setModel(model);
    }

    public JTable getTable() {
        return table;
    }
}
