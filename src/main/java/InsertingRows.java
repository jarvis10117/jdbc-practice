import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InsertingRows {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/learning_db";
        String user = "postgres";
        String password = "10117";

        String sql = """
        INSERT INTO employees
        (name, email, age, salary, department_id)
        VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "Aman");
            ps.setString(2, "aman@gmail.com");
            ps.setInt(3, 25);
            ps.setInt(4, 60000);
            ps.setInt(5, 2);

            int rows = ps.executeUpdate();

            System.out.println("Rows inserted: " + rows);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
