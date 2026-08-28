import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReadingColumns {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/learning_db";
        String user = "postgres";
        String password = "10117";

        String sql = "SELECT id, name, email,salary FROM employees WHERE salary > ? ORDER BY id ";
        try(Connection conn = DriverManager.getConnection(url,user,password);
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, 50000);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    int salary = rs.getInt("salary");
                    System.out.println(id + "|  " + name + "| " + email + "| " + salary);
                }
                System.out.println("\n<---------------------------------------->\n");
            }



        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        int departmentId = 2;
        int minimumSalary = 50000;

        String sql2 = """
        SELECT *
        FROM employees
        WHERE department_id = ?
        AND salary > ?
        """;

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql2)) {

            ps.setInt(1, departmentId);
            ps.setInt(2, minimumSalary);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id") + " | " +
                                    rs.getString("name") + " | " +
                                    rs.getInt("salary")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
