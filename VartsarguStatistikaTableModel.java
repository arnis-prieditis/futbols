package futbols;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class VartsarguStatistikaTableModel extends AbstractTableModel{
    
    private final String[] columns = {
            "Vieta", "Vards", "Uzvards", "Komanda", "Nr", "Spēles", "Ielaistie vārti", "Vid. ielaistie vārti"
    };

    private List<VartsargaStatistikasRezultats> data;

    public VartsarguStatistikaTableModel(List<VartsargaStatistikasRezultats> data) {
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
        VartsargaStatistikasRezultats stats = data.get(row);

        Object value;
        switch (column) {
            case 0:
                value = row + 1;
                break;
            case 1:
                value = stats.vards;
                break;
            case 2:
                value = stats.uzvards;
                break;
            case 3:
                value = stats.komanda;
                break;
            case 4:
                value = stats.speletajs_nr;
                break;
            case 5:
                value = stats.spelu_skaits;
                break;
            case 6:
                value = stats.ielaistie_varti;
                break;
            case 7:
                value = stats.videji_ielaistie_varti;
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
