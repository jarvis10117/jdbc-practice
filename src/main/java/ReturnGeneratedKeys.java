import java.sql.*;

public class ReturnGeneratedKeys {
    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5432/learning_db";
        String user = "postgres";
        String password = "10117";

        String name = "Generated User";
        String email = "generated@gmail.com";
        int age = 25;
        int salary = 50000;
        int department_id = 1;

        String sql = """
        INSERT INTO employees
        (name, email, age, salary, department_id)
        VALUES (?, ?, ?, ?, ?)
        """;

        try(Connection conn = DriverManager.getConnection(url,user,password);
            PreparedStatement ps = conn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setInt(4, salary);
            ps.setInt(5, department_id);

            int row = ps.executeUpdate();
            System.out.println("Rows inserted: " + row);

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    System.out.println("Generated ID: " + generatedId);
                }
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
