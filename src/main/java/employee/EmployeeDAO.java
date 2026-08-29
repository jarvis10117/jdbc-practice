package employee;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    private final String url = "jdbc:postgresql://localhost:5432/learning_db";
    private final String user = "postgres";
    private final String password = "10117";


    public Employee findById(int id) {
        try (Connection conn = DriverManager.getConnection(url, user, password); PreparedStatement ps = conn.prepareStatement("select id, name, email, age, salary, department_id from employees where id = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    int age = rs.getInt("age");
                    int salary = rs.getInt("salary");
                    int departmentId = rs.getInt("department_id");

                    return new Employee(userId, name, email, age, salary, departmentId);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null; // Return null if no employee matches the given ID
    }

    public List<Employee> findAll(){
        List<Employee> employees = new ArrayList<>();

        try(Connection conn = DriverManager.getConnection(url,user,password);
            PreparedStatement ps = conn.prepareStatement("select id, name, email, age, salary, department_id from employees")) {

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    int userId = rs.getInt("id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    int age = rs.getInt("age");
                    int salary = rs.getInt("salary");
                    int departmentId = rs.getInt("department_id");

                    Employee employee = new Employee(userId, name, email, age, salary, departmentId);
                    employees.add(employee);


                }
                return employees;
            }

        }catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }


    public Employee insert(Employee emp) {
        String sql = "INSERT INTO employees (name, email, age, salary,department_id) VALUES (?, ?, ?, ?,?) RETURNING id";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, emp.getName());
            ps.setString(2, emp.getEmail());
            ps.setInt(3, emp.getAge());
            ps.setInt(4, emp.getSalary());
            ps.setInt(5, emp.getDepartmentId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    emp.setId(rs.getInt("id"));
                }
            }

            return emp;

        } catch (SQLException e) {
            throw new RuntimeException("Error inserting employee", e);
        }
    }

    public Employee update(Employee emp) {
        String sql = "UPDATE employees SET name = ?, email = ?, age = ?, salary = ?, department_id = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, emp.getName());
            ps.setString(2, emp.getEmail());
            ps.setInt(3, emp.getAge());
            ps.setInt(4, emp.getSalary());
            ps.setInt(5, emp.getDepartmentId());
            ps.setInt(6, emp.getId());

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated == 0) {
                throw new SQLException("Update failed, employee not found with ID: " + emp.getId());
            }
            return emp;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating employee", e);
        }
    }

    public void delete(Employee emp){
        String sql = """
                DELETE
                FROM public.employees
                WHERE id = ?;
                """;
        try(Connection conn = DriverManager.getConnection(url,user,password);
            PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setInt(1, emp.getId());

             if(0 < ps.executeUpdate()){
                 emp.setDeleted(true);
             }

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting employee", e);
        }

    }
}
