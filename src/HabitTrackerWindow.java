import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.Statement;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class HabitTrackerWindow {

    private JPanel panel1;
    private JTable habitTable;
    private JTextField habitInput;
    private JButton addButton;
    private JButton saveButton;
    private JButton loadButton;
    private JLabel Habit;

    private DefaultTableModel tableModel;
    private final HabitData habitData = new HabitData();

    public HabitTrackerWindow() {

        tableModel = new DefaultTableModel(new Object[]{"Habit", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        habitTable.setModel(tableModel);

        addButton.addActionListener(e -> addHabitToDB());
        loadButton.addActionListener(e -> loadFromDB());
        saveButton.addActionListener(e -> saveToDB());
        habitInput.addActionListener(e -> addHabitToDB());

    }

    private void addHabitToDB() {
        String habit = habitInput.getText().trim();
        if (habit.isEmpty()) {
            JOptionPane.showMessageDialog(panel1, "Please enter a habit!",
                    "Missing Habit", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ZonedDateTime now = ZonedDateTime.now();
        String currentTime = ZonedDateTime.now()
                .format(DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH));

        tableModel.addRow(new Object[]{habit, currentTime});
        habitInput.setText("");
        habitInput.requestFocus();
    }


    private void saveToDB() {
        try {
            String deleteSql = "DELETE FROM habits";
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(deleteSql);
            }

            int rowCount = tableModel.getRowCount();
            for (int i = 0; i < rowCount; i++) {
                String habit = (String) tableModel.getValueAt(i, 0);
                habitData.insertHabit(habit);
            }

            JOptionPane.showMessageDialog(panel1,
                    "Saved " + rowCount + " habits to database!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(panel1,
                    "Cannot save database!" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromDB() {
        try {
            tableModel.setRowCount(0);

            List<String[]> rows = habitData.loadAllHabits();
            for (String[] r : rows) {
                tableModel.addRow(new Object[]{r[0], r[1]});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(panel1, "Cannot load from database!" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Habit Tracker");
            HabitTrackerWindow window = new HabitTrackerWindow();
            frame.setContentPane(window.panel1);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
