package hospital;

import java.awt.*;
import java.io.FileNotFoundException;
import java.util.function.IntConsumer;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class HospitalFrame extends JFrame {
    private final String[] columns = { "ID", "Name", "Age", "Gender", "Disease", "Doctor", "Room", "Status" };
   
    private final JTextField[] inputs = new JTextField[7];
    private final DefaultTableModel model = new DefaultTableModel(columns, 0) {
        public boolean isCellEditable(int row, int column) {
            return false; 
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField searchField = new JTextField(20);
    private final JLabel countLabel = new JLabel();

    public HospitalFrame() {
        setTitle("Hospital Patient Management System");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 10));
        form.setBorder(BorderFactory.createTitledBorder("Patient Details"));
        for (int i = 0; i < inputs.length; i++) {
            inputs[i] = new JTextField();
            form.add(new JLabel(columns[i] + ":"));
            form.add(inputs[i]);
        }
        addButton(form, "Add", () -> savePatient(-1));
        addRowButton(form, "Update", row -> savePatient(row));
        addRowButton(form, "Delete", row -> deletePatient(row));
        addRowButton(form, "Discharge", row -> dischargePatient(row));
        addButton(form, "Clear", () -> clearForm());
        JPanel left = new JPanel(); 
        left.add(form);
        
        JPanel top = new JPanel();
        top.add(new JLabel("Search:"));
        top.add(searchField);
        searchField.addActionListener(e -> search());
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillForm());
        add(top, BorderLayout.NORTH);
        add(left, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(countLabel, BorderLayout.SOUTH);
        FileHandler.load(model);
        updateCount();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HospitalFrame().setVisible(true));
    }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    
    private void savePatient(int row) {
        String[] data = new String[columns.length];
        data[7] = row == -1 ? "Admitted" : (String) model.getValueAt(row, 7);
        for (int i = 0; i < inputs.length; i++) {
            data[i] = inputs[i].getText().replace(",", " ").trim(); 
            if (data[i].isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in " + columns[i]);
                return;
            }
        }
        if (!data[2].matches("\\d{1,3}")) {
            JOptionPane.showMessageDialog(this, "Age must be a number");
            return;
        }
        for (int i = 0; i < model.getRowCount(); i++) {
            if (i != row && data[0].equalsIgnoreCase((String) model.getValueAt(i, 0))) {
                JOptionPane.showMessageDialog(this, "This ID is already used");
                return;
            }
        }
        if (row != -1) {
            model.removeRow(row); 
        }
        model.insertRow(row == -1 ? model.getRowCount() : row, data);
        saveChanges();
    }

    
    private int selectedRow() {
        int row = table.getSelectedRow();
        return row == -1 ? -1 : table.convertRowIndexToModel(row);
    }

    
    private void addRowButton(JPanel panel, String text, IntConsumer action) {
        addButton(panel, text, () -> {
            if (selectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "Select a patient first");
            } else {
                action.accept(selectedRow());
            }
        });
    }

    private void dischargePatient(int row) {
        model.setValueAt("Discharged", row, 7);
        saveChanges();
    }

    private void deletePatient(int row) {
        int answer = JOptionPane.showConfirmDialog(this, "Delete this patient?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            saveChanges();
        }
    }

    private void saveChanges() {
        try {
            FileHandler.save(model);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Could not save the file");
        }
        updateCount();
        clearForm();
    }

    private void updateCount() {
        countLabel.setText("  Total patients: " + model.getRowCount());
    }

    
    private void fillForm() {
        int row = selectedRow();
        for (int i = 0; row != -1 && i < inputs.length; i++) {
            inputs[i].setText((String) model.getValueAt(row, i));
        }
    }

    private void clearForm() {
        table.clearSelection();
        for (JTextField input : inputs) {
            input.setText("");
        }
    }

    private void search() {
        
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(searchField.getText())));
    }
}
