package rubrica;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.function.Consumer;

public class RecordDetailDialog extends JDialog {
    private final JTextField aziendaField;
    private final JTextField indirizzoField;
    private final JTextField paeseField;
    private final JTextField provinciaField;
    private final JTextField nazioneField;
    private final JTextField prefissoField;
    private final JTextField telefonoField;

    private final JTextField direttoreField;
    private final JTextField telefonoDirettoreField;
    private final JTextField riferimentoField;

    private final JTextField riferimentoTelefonoField;
    private final JTextField richiestaField;
    private final JTextField materialeAcquistatoField;

    private final JTextArea noteField;
    private final JTextField ultimoAcquistoField;

    RecordDetailDialog(Frame owner, String title, ContactRecord r, Consumer<ContactRecord> onSave) {
        super(owner, title, true);
        setSize(560, 620);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        // 7-column base fields
        JPanel baseGrid = new JPanel(new GridLayout(0, 2, 8, 6));
        aziendaField = addLabeledField(baseGrid, "Azienda", r.azienda());
        indirizzoField = addLabeledField(baseGrid, "Indirizzo", r.indirizzo());
        paeseField = addLabeledField(baseGrid, "Paese", r.paese());
        provinciaField = addLabeledField(baseGrid, "Provincia", r.provincia());
        nazioneField = addLabeledField(baseGrid, "Nazione", r.nazione());
        prefissoField = addLabeledField(baseGrid, "Prefisso int.", r.prefisso());
        telefonoField = addLabeledField(baseGrid, "Telefono", r.telefono());

        JPanel verticalExtra = new JPanel();
        verticalExtra.setLayout(new BoxLayout(verticalExtra, BoxLayout.Y_AXIS));

        direttoreField = new JTextField(r.direttore());
        telefonoDirettoreField = new JTextField(r.telefonoDirettore());
        verticalExtra.add(createPersonRow(direttoreField, telefonoDirettoreField, "Direttore"));

        riferimentoField = new JTextField(r.riferimento());
        riferimentoTelefonoField = new JTextField(r.telefonoRiferimento());
        verticalExtra.add(createPersonRow(riferimentoField, riferimentoTelefonoField, "Riferimento"));

        richiestaField = new JTextField(r.richiesta());
        verticalExtra.add(createVerticalField("Richiesta", richiestaField));

        materialeAcquistatoField = new JTextField(r.materialeAcquistato());
        verticalExtra.add(createVerticalField("Materiale acquistato", materialeAcquistatoField));

        ultimoAcquistoField = new JTextField(r.ultimoAcquisto());
        verticalExtra.add(createVerticalField("Ultimo acquisto", ultimoAcquistoField));

        noteField = new JTextArea(r.note(), 4, 30);
        noteField.setLineWrap(true);
        noteField.setWrapStyleWord(true);
        verticalExtra.add(createNotesField(noteField));

        JPanel centerStack = new JPanel();
        centerStack.setLayout(new BoxLayout(centerStack, BoxLayout.Y_AXIS));
        baseGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        verticalExtra.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerStack.add(baseGrid);
        centerStack.add(Box.createVerticalStrut(10));
        centerStack.add(verticalExtra);

        JScrollPane scrollPane = new JScrollPane(centerStack);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JButton saveBtn = new JButton("Salva");
        JButton cancelBtn = new JButton("Cancella");

        saveBtn.addActionListener(e -> {
            ContactRecord updated = new ContactRecord(
                    aziendaField.getText().trim(),
                    indirizzoField.getText().trim(),
                    paeseField.getText().trim(),
                    provinciaField.getText().trim(),
                    nazioneField.getText().trim(),
                    prefissoField.getText().trim(),
                    telefonoField.getText().trim(),
                    direttoreField.getText().trim(),
                    telefonoDirettoreField.getText().trim(),
                    riferimentoField.getText().trim(),
                    riferimentoTelefonoField.getText().trim(),
                    richiestaField.getText().trim(),
                    materialeAcquistatoField.getText().trim(),
                    ultimoAcquistoField.getText().trim(),
                    noteField.getText().trim()
            );
            onSave.accept(updated);
            dispose();

            CsvManager.data.remove(r);
            CsvManager.data.add(updated);
            CsvManager.markEdited();
        });
        cancelBtn.addActionListener(e -> dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.add(cancelBtn);
        bottom.add(saveBtn);

        root.add(scrollPane, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private static JTextField addLabeledField(JPanel grid, String label, String value) {
        grid.add(new JLabel(label + ":"));
        JTextField tf = new JTextField(value);
        grid.add(tf);
        return tf;
    }

    private static JPanel createPersonRow(JTextField name, JTextField phone, String prefixTip) {
        JPanel row = new JPanel(new GridLayout(1, 3, 6, 0));
        row.setBorder(new EmptyBorder(5, 6, 5, 6));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        name.setToolTipText(prefixTip + " - Nome");
        phone.setToolTipText(prefixTip + " - Telefono");

        row.add(new JLabel(prefixTip));
        row.add(name);
        row.add(phone);
        return row;
    }

    private static JPanel createVerticalField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setBorder(new EmptyBorder(4, 6, 6, 6));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        JLabel lbl = new JLabel(label);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel createNotesField(JComponent area) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setBorder(new EmptyBorder(4, 6, 6, 6));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel("Note");
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }
}
