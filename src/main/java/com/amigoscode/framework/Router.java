package com.amigoscode.framework;

import com.amigoscode.framework.annotations.*;
import com.amigoscode.framework.json.Json;

import java.lang.reflect.Method;
import java.util.*;

// The Router is responsible for mapping HTTP requests to controller methods.
// It's the equivalent of Spring's DispatcherServlet — the thing that says
// "GET /api/users should call UserController.getAllUsers()".
public class Router {

    // A Route binds an HTTP method + URL path to a specific controller method.
    // Example: Route("GET", "/api/users", userControllerInstance, getAllUsersMethod)
    record Route(String httpMethod, String path, Object controller, Method method) {}

    // The route table — all registered routes in the application
    private final List<Route> routes = new ArrayList<>();

    // Scans a @RestController class for @Get methods and registers them as routes.
    // This is called once at startup for each controller.
    public void registerController(Object controller) {
        Class<?> clazz = controller.getClass();
        // Only process classes annotated with @RestController
        if (!clazz.isAnnotationPresent(RestController.class)) {
            return;
        }

        // Read the controller's shared prefix from @RequestMapping("/api/v1/users").
        // If the class has no @RequestMapping, the prefix is just an empty string.
        String basePath = clazz.isAnnotationPresent(RequestMapping.class)
                ? clazz.getAnnotation(RequestMapping.class).value()
                : "";

        // Scan every method in the controller class
        for (Method method : clazz.getDeclaredMethods()) {
            // Check for @Get annotation and register the route
            if (method.isAnnotationPresent(Get.class)) {
                // Combine the controller prefix with the method path:
                // "/api/v1/users" + "" → "/api/v1/users"
                String path = joinPaths(basePath, method.getAnnotation(Get.class).value());
                routes.add(new Route("GET", path, controller, method));
            }
        }
    }

    // Glues a controller's base path and a method's path into one URL,
    // making sure we end up with exactly one slash between them.
    private static String joinPaths(String basePath, String methodPath) {
        // Drop a trailing slash on the base so "/api/" + "/users" doesn't become "/api//users"
        String base = basePath.endsWith("/") ? basePath.substring(0, basePath.length() - 1) : basePath;
        // The method may contribute nothing at all — then the base path is the whole route
        if (methodPath.isEmpty() || methodPath.equals("/")) {
            return base.isEmpty() ? "/" : base;
        }
        // Make sure the method part starts with a slash before appending it
        return base + (methodPath.startsWith("/") ? methodPath : "/" + methodPath);
    }

    // Handles an incoming HTTP request by finding a matching route and invoking it.
    // Returns a Result with the status code and JSON response body.
    public Result handle(String httpMethod, String path) {
        // Try each registered route to find a match
        for (Route route : routes) {
            // Check if both the HTTP method and path match
            if (route.httpMethod().equals(httpMethod) && route.path().equals(path)) {
                // We found a match — invoke the controller method
                return invoke(route);
            }
        }
        // No route matched — return 404
        return new Result(404, "{\"error\":\"Not Found\"}");
    }

    // The response from handling a request — contains an HTTP status code and JSON body
    record Result(int statusCode, String body) {}

    // Invokes the matched controller method and returns the result as JSON.
    private Result invoke(Route route) {
        try {
            // Call the controller method via reflection and get the return value
            Object result = route.method().invoke(route.controller());
            // Convert the return value to JSON for the HTTP response
            String json = Json.toJson(result);
            return new Result(200, json);
        } catch (Exception e) {
            // If anything goes wrong, return a 500 error with the exception message
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            return new Result(500, "{\"error\":\"" + cause.getMessage() + "\"}");
        }
    }
}
