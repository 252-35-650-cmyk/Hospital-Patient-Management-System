package hospital;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;
import javax.swing.table.DefaultTableModel;


public class FileHandler {
    private static final String FILE_NAME = "patients.csv";

    public static void save(DefaultTableModel model) throws FileNotFoundException {
        try (PrintWriter out = new PrintWriter(FILE_NAME)) {
            for (int row = 0; row < model.getRowCount(); row++) {
                String line = "";
                for (int col = 0; col < model.getColumnCount(); col++) {
                    line += model.getValueAt(row, col) + ",";
                }
                out.println(line);
            }
        }
    }

    public static void load(DefaultTableModel model) {
        try (Scanner in = new Scanner(new File(FILE_NAME))) {
            while (in.hasNextLine()) {
                Object[] parts = in.nextLine().split(",");
                if (parts.length == model.getColumnCount()) { 
                    model.addRow(parts);
                }
            }
        } catch (FileNotFoundException e) {
           
        }
    }
}
