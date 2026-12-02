import java.sql.*;

public class Database {

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:neural_net.db");
    }

    public static void initTables() {
        try {
            Connection conn = connect();
            Statement stmt = conn.createStatement();
            String sql = """
                    CREATE TABLE IF NOT EXISTS training_runs(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    hidden_nodes INTEGER NOT NULL,
                    learning_rate REAL NOT NULL,
                    final_loss REAL NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                    )""";
            stmt.execute(sql);
            System.out.println("SQL table is ready!");
            conn.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("שגיאה במסד הנתונים: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        initTables();
    }
}