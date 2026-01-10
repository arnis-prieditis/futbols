package futbols;

import javax.swing.table.DefaultTableCellRenderer;
import java.text.DecimalFormat;

public class OneDecimalRenderer extends DefaultTableCellRenderer {

    private static final DecimalFormat FORMAT = new DecimalFormat("#0.0");

    @Override
    protected void setValue(Object value) {
        if (value instanceof Number) {
            setText(FORMAT.format(value));
        } else {
            super.setValue(value);
        }
    }
}

