package employee;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class SimpleHttpServer {
    private static final EmployeeDAO dao = new EmployeeDAO();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/employees", exchange -> {
            try {
                String method = exchange.getRequestMethod();
                if ("GET".equals(method)) {
                    // --- YOUR EXISTING GET LOGIC (Keep it exactly as it was) ---
                    List<Employee> employees = dao.findAll();
                    String jsonResponse = objectMapper.writeValueAsString(employees);
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(jsonResponse.getBytes());
                    os.close();
                }
                else if ("POST".equals(method)) {
                    // --- NEW POST LOGIC (Pay attention) ---

                    // 1. Read the request body
                    InputStream is = exchange.getRequestBody();
                    String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                    is.close();

                    // 2. Parse JSON into a Map (since we don't have an ID yet)
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> jsonMap = objectMapper.readValue(body, java.util.Map.class);

                    // 3. Extract fields. If they are missing, throw an error.
                    String name = (String) jsonMap.get("name");
                    String email = (String) jsonMap.get("email");
                    int age = (int) jsonMap.get("age");
                    int salary = (int) jsonMap.get("salary");
                    int departmentId = (int) jsonMap.get("departmentId");

                    // 4. Basic validation (You are a backend dev now. Validate inputs.)
                    if (name == null || email == null || age <= 0 || salary <= 0) {
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        String error = "{\"error\": \"Missing or invalid fields (name, email, age, salary required)\"}";
                        exchange.sendResponseHeaders(400, error.getBytes().length);
                        OutputStream os = exchange.getResponseBody();
                        os.write(error.getBytes());
                        os.close();
                        return;
                    }

                    // 5. Insert into DB
                    Employee newEmp = new Employee(0, name, email, age, salary, departmentId);
                    Employee saved = dao.insert(newEmp);

                    // 6. Return 201 Created with the saved employee
                    String jsonResponse = objectMapper.writeValueAsString(saved);
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(201, jsonResponse.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(jsonResponse.getBytes());
                    os.close();
                }
               else if ("PUT".equals(method)) {
                   int uriId;
                   try {
                       String[] uri =  exchange.getRequestURI().getPath().split("/");
                       uriId =  Integer.parseInt(uri[uri.length-1]);
                   }catch (Exception e){

                   }


                    byte[] bodyBytes = exchange.getRequestBody().readAllBytes();
                    String jsonRequest = new String(bodyBytes);
                    System.out.println("jsonRequest = " + jsonRequest);
               }
                else {

                    exchange.sendResponseHeaders(405, -1); // Method Not Allowed
                }
            } catch (Exception e) {
                e.printStackTrace();
                String error = "{\"error\": \"Internal Server Error: " + e.getMessage() + "\"}";
                try {
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(500, error.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(error.getBytes());
                    os.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        server.setExecutor(null); // Use default executor
        server.start();

        System.out.println("🚀 Server is running on http://localhost:8080/employees");
        System.out.println("Press Ctrl+C to stop.");
    }

}
