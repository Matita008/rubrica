package rubrica;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ContactsTableApp extends JFrame {
    private static final String[] TABLE_COLUMNS = {
            "Nome", "Indirizzo", "Paese", "Provincia", "Nazione", "Prefisso int.", "Telefono"
    };

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<ContactRecord> records = new ArrayList<>();

    public ContactsTableApp() {
        super("Rubrica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 520);
        setLocationRelativeTo(null);

        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    openSelectedRecord();
                }
            }
        });

        // Top toolbar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton addButton = new JButton("Aggiungi");
        JButton openButton = new JButton("Visualizza");

        addButton.addActionListener(e -> addNewRecord());
        openButton.addActionListener(e -> openSelectedRecord());

        topBar.add(addButton);
        topBar.add(openButton);

        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void init() {
        records.clear();
        records.addAll(CsvManager.data);
        tableModel.setRowCount(0);
        for (ContactRecord r : records) {
            tableModel.addRow(toTableRow(r));
        }
    }

    private static Object[] toTableRow(ContactRecord r) {
        return new Object[]{
                r.azienda(), r.indirizzo(), r.paese(), r.provincia(), r.nazione(), r.prefisso(), r.telefono()
        };
    }

    private void addNewRecord() {
        RecordDetailDialog dialog = new RecordDetailDialog(this, "Nuovo", ContactRecord.empty(), saved -> {
            records.add(saved);
            tableModel.addRow(toTableRow(saved));
            int newModelRow = records.size() - 1;
            int newViewRow = table.convertRowIndexToView(newModelRow);
            if (newViewRow != -1) {
                table.setRowSelectionInterval(newViewRow, newViewRow);
                table.scrollRectToVisible(table.getCellRect(newViewRow, 0, true));
            }
        });
        dialog.setVisible(true);
    }

    private void openSelectedRecord() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona una riga");
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        ContactRecord current = records.get(modelRow);

        RecordDetailDialog dialog = new RecordDetailDialog(this, current.azienda(), current, saved -> {
            records.set(modelRow, saved);
            Object[] row = toTableRow(saved);
            for (int col = 0; col < row.length; col++) {
                tableModel.setValueAt(row[col], modelRow, col);
            }
        });
        dialog.setVisible(true);
    }
}
