package employee;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.Executors;

public class a {

    private static final EmployeeDAO dao = new EmployeeDAO();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/employees", new EmployeeHandler());

        // Handle concurrent requests instead of one at a time
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("🚀 Server is running on http://localhost:8080/employees");
        System.out.println("Press Ctrl+C to stop.");
    }

    /**
     * Routes:
     *   GET    /employees        -> list all
     *   GET    /employees/{id}   -> get one
     *   POST   /employees        -> create
     *   PUT    /employees/{id}   -> update
     *   DELETE /employees/{id}   -> delete
     */
    static class EmployeeHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath(); // e.g. "/employees" or "/employees/5"

            try {
                Integer id = extractId(path);

                switch (method) {
                    case "GET":
                        if (id == null) {
                            handleFindAll(exchange);
                        } else {
                            handleFindById(exchange, id);
                        }
                        break;

                    case "POST":
                        if (id != null) {
                            sendJson(exchange, 400, errorJson("POST must be to /employees, not /employees/{id}"));
                        } else {
                            handleInsert(exchange);
                        }
                        break;

                    case "PUT":
                        if (id == null) {
                            sendJson(exchange, 400, errorJson("PUT requires an id: /employees/{id}"));
                        } else {
                            handleUpdate(exchange, id);
                        }
                        break;

                    case "DELETE":
                        if (id == null) {
                            sendJson(exchange, 400, errorJson("DELETE requires an id: /employees/{id}"));
                        } else {
                            handleDelete(exchange, id);
                        }
                        break;

                    default:
                        sendJson(exchange, 405, errorJson("Method not allowed: " + method));
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendJson(exchange, 500, errorJson("Internal server error: " + e.getMessage()));
            }
        }

        // ---------- Handlers ----------

        private void handleFindAll(HttpExchange exchange) throws IOException {
            List<Employee> employees = dao.findAll();
            sendJson(exchange, 200, objectMapper.writeValueAsString(employees));
        }

        private void handleFindById(HttpExchange exchange, int id) throws IOException {
            Employee employee = dao.findById(id);
            if (employee == null) {
                sendJson(exchange, 404, errorJson("No employee found with id " + id));
            } else {
                sendJson(exchange, 200, objectMapper.writeValueAsString(employee));
            }
        }

        private void handleInsert(HttpExchange exchange) throws IOException {
            Employee incoming = readBody(exchange, Employee.class);
            if (incoming == null) {
                sendJson(exchange, 400, errorJson("Request body could not be parsed as an Employee"));
                return;
            }
            Employee saved = dao.insert(incoming);
            sendJson(exchange, 201, objectMapper.writeValueAsString(saved));
        }

        private void handleUpdate(HttpExchange exchange, int id) throws IOException {
            Employee existing = dao.findById(id);
            if (existing == null) {
                sendJson(exchange, 404, errorJson("No employee found with id " + id));
                return;
            }

            Employee incoming = readBody(exchange, Employee.class);
            if (incoming == null) {
                sendJson(exchange, 400, errorJson("Request body could not be parsed as an Employee"));
                return;
            }
            incoming.setId(id); // ensure the path id wins over anything in the body

            Employee updated = dao.update(incoming);
            sendJson(exchange, 200, objectMapper.writeValueAsString(updated));
        }

        private void handleDelete(HttpExchange exchange, int id) throws IOException {
            Employee existing = dao.findById(id);
            if (existing == null) {
                sendJson(exchange, 404, errorJson("No employee found with id " + id));
                return;
            }

            boolean wasDeleted = dao.delete(id);
            if (wasDeleted) {
                exchange.sendResponseHeaders(204, -1); // No Content, no body
            } else {
                sendJson(exchange, 500, errorJson("Delete failed for id " + id));
            }
        }

        // ---------- Helpers ----------

        /**
         * Pulls the numeric id off the end of the path, if present.
         * "/employees"     -> null
         * "/employees/"    -> null
         * "/employees/42"  -> 42
         */
        private Integer extractId(String path) {
            String trimmed = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
            String[] parts = trimmed.split("/");
            if (parts.length == 3 && "employees".equals(parts[1])) {
                try {
                    return Integer.parseInt(parts[2]);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        }

        private <T> T readBody(HttpExchange exchange, Class<T> type) {
            try (InputStream is = exchange.getRequestBody()) {
                byte[] bytes = is.readAllBytes();
                if (bytes.length == 0) return null;
                return objectMapper.readValue(bytes, type);
            } catch (IOException e) {
                return null;
            }
        }

        private void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
            byte[] bytes = json.getBytes();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        private String errorJson(String message) {
            return "{\"error\": \"" + message.replace("\"", "'") + "\"}";
        }
    }
}