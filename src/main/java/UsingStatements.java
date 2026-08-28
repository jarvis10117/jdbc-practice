import java.sql.*;

public class UsingStatements {
    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5432/learning_db";
        String username = "postgres";
        String password = "10117";

        String sql = "SELECT id, name, salary\n" +
                "FROM employees\n" +
                "WHERE salary > 50000 ORDER BY id;";

        try (Connection conn = DriverManager.getConnection(url, username, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double salary = rs.getInt("salary");

                System.out.println(id + " | " + name + " | " + salary);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }
}