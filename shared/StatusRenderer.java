import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;

// Inheritance + overriding: a normal table cell that also colours the "Status" column
public class StatusRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
            boolean focused, int row, int column) {
        super.getTableCellRendererComponent(table, value, selected, false, row, column);
        String text = value == null ? "" : value.toString();
        setToolTipText(text);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        if ("Status".equals(table.getColumnName(column))) {
            setForeground(Theme.statusColor(text));
            setFont(getFont().deriveFont(Font.BOLD));
        } else {
            setForeground(Theme.TEXT);
        }
        return this;
    }
}
