package futbols;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class KomanduStatistikaTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Vieta", "Komanda", "Punkti", "Uzv. pamatl.", "Zaud. pamatl.", "Uzv. papildl.", "Zaud. papildl.", "Iegūtie vārti", "Zaudētie vārti"
    };

    private List<KomandasStatistikasRezultats> data;

    public KomanduStatistikaTableModel(List<KomandasStatistikasRezultats> data) {
        this.data = data;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        KomandasStatistikasRezultats stats = data.get(row);

        Object value;
        switch (column) {
            case 0:
                value = row + 1;
                break;
            case 1:
                value = stats.komanda;
                break;
            case 2:
                value = stats.punkti;
                break;
            case 3:
                value = stats.uzvaras_pamatlaika;
                break;
            case 4:
                value = stats.zaudejumi_pamatlaika;
                break;
            case 5:
                value = stats.uzvaras_papildlaika;
                break;
            case 6:
                value = stats.zaudejumi_papildlaika;
                break;
            case 7:
                value = stats.iegutie_varti;
                break;
            case 8:
                value = stats.zaudetie_varti;
                break;
            default:
                value = null;
        }
        return value;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
