import java.sql.*;

public class Database {

    public static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:neural_net.db");
        Statement stmt = conn.createStatement();
        stmt.execute("PRAGMA foreign_keys = ON;");
        stmt.close();
        return conn;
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
            String sqlLoss = """
                    CREATE TABLE IF NOT EXISTS loss_points(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    run_id INTEGER NOT NULL,
                    epoch INTEGER NOT NULL,
                    loss_value REAL NOT NULL,
                    FOREIGN KEY (run_id) REFERENCES training_runs(id))
                    """;
            stmt.execute(sql);
            stmt.execute(sqlLoss);
            System.out.println("SQL table is ready!");
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            System.err.println("שגיאה במסד הנתונים: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static int saveTrainingRun(int hiddenNodes, double learningRate, double finalLoss) {
        try {
            String sql = "INSERT INTO training_runs (hidden_nodes, learning_rate, final_loss) VALUES (?, ?, ?)";
            Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, hiddenNodes);
            pstmt.setDouble(2, learningRate);
            pstmt.setDouble(3, finalLoss);
            pstmt.executeUpdate();
            ResultSet keys = pstmt.getGeneratedKeys();
            int runId = -1;
            if (keys.next()) {
                runId = keys.getInt(1);
            }
            keys.close();
            pstmt.close();
            conn.close();
            return runId;
        } catch (SQLException e) {
            System.err.println("Error saving training run: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    public static void printAllRuns() {
        try {
            Connection conn = connect();
            Statement stmt = conn.createStatement();
            String sql = "SELECT * FROM training_runs";
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                System.out.println(
                        "ID: " + rs.getInt("id")
                                + ", Hidden Nodes: "
                                + rs.getInt("hidden_nodes")
                                + ", Learning Rate: "
                                + rs.getDouble("learning_rate")
                                + ", Final Loss: "
                                + rs.getDouble("final_loss")
                                + ", Created At: "
                                + rs.getString("created_at"));
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            System.out.println("Error retrieving training runs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void saveLossPoints(int runId, double[] lossHistory) {
        try {
            String sql = "INSERT INTO loss_points (run_id, epoch, loss_value) VALUES (?, ?, ?)";
            Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            for (int i = 0; i < lossHistory.length; i++) {
                pstmt.setInt(1, runId);
                pstmt.setInt(2, i + 1);
                pstmt.setDouble(3, lossHistory[i]);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            pstmt.close();
            conn.close();
        } catch (SQLException e) {
            System.out.println("Error saving loss points: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // initTables();
        // System.out.println(saveTrainingRun(4, 0.1, 0.0004));
        // System.out.println(saveTrainingRun(4, 0.1, 0.0004));
        printAllRuns();
        int id = saveTrainingRun(4, 0.1, 0.005);
        double[] lossHistory = { 0.1, 0.05, 0.02, 0.01, 0.005 };
        saveLossPoints(id, lossHistory);
        System.out.println("Saved loss points for run ID: " + id);
    }
}