package employee;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class SimpleHttpServer {
    private static final EmployeeDAO dao = new EmployeeDAO();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/employees", exchange -> {
            try {
                String method = exchange.getRequestMethod();
                if ("GET".equals(method)) {

                    List<Employee> employees = dao.findAll();

                    String jsonResponse = objectMapper.writeValueAsString(employees);
                    sendResponse(exchange,200,jsonResponse);

                }
                else if ("POST".equals(method)) {

                    InputStream is = exchange.getRequestBody();
                    String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                    is.close();

                    EmployeeDto dto;
                    try {
                        dto = objectMapper.readValue(body, EmployeeDto.class);
                    } catch (Exception e) {
                        sendResponse(exchange, 400, "{\"error\": \"Malformed JSON or invalid data types\"}");
                        return;
                    }

                    if (dto.getName() == null || dto.getName().isBlank() ||
                            dto.getEmail() == null || dto.getEmail().isBlank() ||
                            dto.getAge() == null || dto.getAge() <= 0 ||
                            dto.getSalary() == null || dto.getSalary() <= 0) {
                        sendResponse(exchange, 400, "{\"error\": \"Missing or invalid required fields\"}");
                        return;
                    }

                    Employee newEmp = new Employee(
                            0,
                            dto.getName(),
                            dto.getEmail(),
                            dto.getAge(),
                            dto.getSalary(),
                            dto.getDepartmentId()
                    );
                    Employee saved = dao.insert(newEmp);
                    String jsonResponse = objectMapper.writeValueAsString(saved);
                    sendResponse(exchange,201,jsonResponse);
                }
                else if ("PUT".equals(method)) {
                    int uriId;
                    try {
                       String[] uri =  exchange.getRequestURI().getPath().split("/");
                       uriId =  Integer.parseInt(uri[uri.length-1]);
                    } catch (Exception e){
                        String error = "{\"error\": \"Invalid or missing numeric ID in URI path\"}";
                        sendResponse(exchange, 400, error);
                        return;
                    }

                    byte[] bodyBytes = exchange.getRequestBody().readAllBytes();
                    EmployeeDto dto;
                    try {
                        dto = objectMapper.readValue(bodyBytes, EmployeeDto.class);
                    } catch (Exception e) {
                        sendResponse(exchange, 400, "{\"error\": \"Malformed JSON or invalid data types\"}");
                        return;
                    }

                    if (dto.getName() == null || dto.getName().isBlank() ||
                            dto.getEmail() == null || dto.getEmail().isBlank() ||
                            dto.getAge() == null || dto.getAge() <= 0 ||
                            dto.getSalary() == null || dto.getSalary() <= 0) {
                        sendResponse(exchange, 400, "{\"error\": \"Missing or invalid required fields\"}");
                        return;
                    }

                    if (dto.getId() != null && !dto.getId().equals(uriId)) {
                        sendResponse(exchange, 400, "{\"error\": \"Payload ID does not match URI ID\"}");
                        return;
                    }


                    Employee existing = dao.findById(uriId);
                    if (existing == null) {
                        sendResponse(exchange, 404, "{\"error\": \"Employee with ID " + uriId + " not found\"}");
                        return;
                    }

                    existing.setName(dto.getName());
                    existing.setEmail(dto.getEmail());
                    existing.setAge(dto.getAge());
                    existing.setSalary(dto.getSalary());
                    existing.setDepartmentId(dto.getDepartmentId());

                    Employee updated = dao.update(existing);
                    String jsonResponse = objectMapper.writeValueAsString(updated);
                    sendResponse(exchange, 200, jsonResponse);
                } else if ("DELETE".equals(method)) {
                    int uriId;
                    try {
                        String[] uri =  exchange.getRequestURI().getPath().split("/");
                        uriId =  Integer.parseInt(uri[uri.length-1]);
                    } catch (Exception e){
                        String error = "{\"error\": \"Invalid or missing numeric ID in URI path\"}";
                        sendResponse(exchange, 400, error);
                        return;
                    }

                    Employee saved = dao.findById(uriId);
                    if (saved == null){
                        sendResponse(exchange,404,"{\"error\": \"Not Found\"}");
                    }
                    else{
                        boolean isDeleted = dao.delete(uriId);
                        if (isDeleted){
                            exchange.getResponseHeaders().set("Content-Type", "application/json");
                            exchange.sendResponseHeaders(204, -1);  // -1 means NO body
                            try (OutputStream os = exchange.getResponseBody()) {
                                os.close(); // Must close, even with empty body
                            }
                        }
                        else {
                            String error = "{\"error\": \"Internal Server Error }";
                            sendResponse(exchange, 500, error);
                        }
                    }
                } else {
                    exchange.sendResponseHeaders(405, -1); // Method Not Allowed
                }
            } catch (Exception e) {
                e.printStackTrace();
                String error = "{\"error\": \"Internal Server Error: " + e.getMessage() + "\"}";
                sendResponse(exchange, 500, error);
            }
        });
        server.setExecutor(null); // Use default executor
        server.start();

        System.out.println("🚀 Server is running on http://localhost:8080/employees");
    }
    private static void sendResponse(HttpExchange exchange, int statusCode, String responseBody) throws IOException {
        byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

}
