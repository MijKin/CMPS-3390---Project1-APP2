import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HabitData {
    public void insertHabit(String habit) throws SQLException {
        String sql = "INSERT INTO habits (habit, date_added) VALUES (?, NOW())";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, habit);
        stmt.executeUpdate();
        stmt.close();
        conn.close();
    }

    public List<String[]> loadAllHabits() throws SQLException {
        List<String[]> list = new ArrayList<>();

        String sql = "SELECT habit, " +
                "DATE_FORMAT(date_added, '%a %b %d %H:%i:%s %Y') as formatted_date " +
                "FROM habits ORDER BY id DESC";

        Connection conn = DatabaseConnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        while (rs.next()) {
            String habit = rs.getString("habit");
            String date = rs.getString("formatted_date") + " PST";
            list.add(new String[]{habit, date});
        }

        rs.close();
        stmt.close();
        conn.close();

        return list;
    }
}
