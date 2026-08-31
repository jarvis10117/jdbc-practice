package employee;


import java.util.List;

public class MainApplication {
    public static void main(String[] args) {
        // 1. Create your DAO
        EmployeeDAO dao = new EmployeeDAO();

        // 2. Test INSERT
        System.out.println("--- Testing INSERT ---");
        Employee newGuy = new Employee(0, "Ruthless Tester", "test@dao.com", 30, 75000, 1);
        Employee saved = dao.insert(newGuy);
        System.out.println("✅ Inserted new employee with ID: " + saved.getId());

        // 3. Test FIND BY ID
        System.out.println("\n--- Testing FIND BY ID ---");
        Employee found = dao.findById(saved.getId());
        // (We'll fix the null problem later. For now, if it's null, crash so you SEE the problem.)
        System.out.println("✅ Found employee: " + found.getName() + ", Salary: " + found.getSalary());

        // 4. Test FIND ALL
        System.out.println("\n--- Testing FIND ALL ---");
        List<Employee> all = dao.findAll();
        System.out.println("✅ Total employees in DB: " + all.size());
        for (Employee e : all) {
            System.out.println(" - " + e.getName() + " (ID: " + e.getId() + ")");
        }

        // 5. Test DELETE
        System.out.println("\n--- Testing DELETE ---");
        boolean wasDeleted = dao.delete(saved.getId());
        System.out.println(wasDeleted ? "✅ Deleted employee with ID: " + saved.getId()
                : "❌ Delete failed, no employee with that ID");


        // 6. Verify deletion
        Employee deletedCheck = dao.findById(saved.getId());
        if (deletedCheck == null) {
            System.out.println("✅ Confirmed deletion: Employee ID " + saved.getId() + " is gone.");
        } else {
            System.out.println("❌ DELETION FAILED! Employee still exists!");
        }
    }
}
