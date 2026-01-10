package futbols;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class SpeletajuStatistikaTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Vards", "Uzvards", "Komanda", "Nr", "Spēles", "Spēles pamatsast.", "Minūtes uz laukuma", "Dzeltenās", "Sarkanās", "Vārti", "Piespēles"
    };

    private List<SpeletajaStatistikasRezultats> data;

    public SpeletajuStatistikaTableModel(List<SpeletajaStatistikasRezultats> data) {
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
        SpeletajaStatistikasRezultats stats = data.get(row);

        Object value;
        switch (column) {
            case 0:
                value = stats.vards;
                break;
            case 1:
                value = stats.uzvards;
                break;
            case 2:
                value = stats.komanda;
                break;
            case 3:
                value = stats.speletajs_nr;
                break;
            case 4:
                value = stats.spelu_skaits;
                break;
            case 5:
                value = stats.spelu_skaits_pamatsastava;
                break;
            case 6:
                value = stats.minutes_uz_laukuma;
                break;
            case 7:
                value = stats.dzeltenas_kartites;
                break;
            case 8:
                value = stats.sarkanas_kartites;
                break;
            case 9:
                value = stats.varti;
                break;
            case 10:
                value = stats.piespeles;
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
