import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Transaction {
    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5432/learning_db";
        String user = "postgres";
        String password = "10117";



        Connection conn = null;

        String sql = """
        UPDATE employees
        SET salary = salary - 5000
        WHERE id = 1;
        """;
        String sql2 = """
        UPDATE employees
        SET salary = salary + 5000
        WHERE id = 2;
        """;
        try {
            conn = DriverManager.getConnection(url, user, password);
            conn.setAutoCommit(false);
            PreparedStatement ps = conn.prepareStatement(sql);
            PreparedStatement ps2 = conn.prepareStatement(sql2);

            int salaryDeduction = ps.executeUpdate();
            System.out.println("salaryDeduction = " + salaryDeduction);
            int salaryIncrement = ps2.executeUpdate();
            System.out.println("salaryIncrement = " + salaryIncrement);



            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

        }
        finally{
            if (conn != null) {
                try {
                    conn.close();

                }catch (SQLException ex){
                    System.out.println(ex.getMessage());
                }
            }
        }
    }
}
