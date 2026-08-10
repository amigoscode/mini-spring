package com.amigoscode.framework;

import com.amigoscode.framework.annotations.Service;
import com.amigoscode.framework.annotations.RestController;
import com.amigoscode.framework.di.Container;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

// The main entry point of the framework — equivalent to SpringApplication.run().
// Bootstraps the entire application: scans classes, creates the DI container,
// registers controllers with the router, and starts the web server.
public class MiniSpring {

    // One-liner to start the entire application — just like SpringApplication.run(App.class, args).
    // mainClass tells us which package to scan for @Service and @RestController classes.
    // port is which port the HTTP server should listen on.
    public static void run(Class<?> mainClass, int port) {
        // All we ever wanted from the class was its package, so hand that to the real run()
        run(mainClass.getPackageName(), port);
    }

    // Same thing, but you name the package to scan yourself.
    // This is the overload to use from a compact source file (Java 25): its class is
    // implicitly declared, so there's no `Main.class` to pass — and it would live in the
    // unnamed package anyway, which we can't scan.
    public static void run(String basePackage, int port) {
        // Fail loudly. Without this, an empty package scans nothing, and you'd get a server
        // that starts happily and answers 404 to every single route.
        if (basePackage == null || basePackage.isBlank()) {
            throw new IllegalArgumentException(
                    "Base package must not be empty — MiniSpring cannot scan the unnamed package."
                            + " Pass a package name, e.g. MiniSpring.run(\"com.amigoscode\", 8080)"
            );
        }

        try {
            // Record the start time so we can print how long startup took
            long start = System.currentTimeMillis();

            // Print the MiniSpring ASCII art banner (just like Spring Boot does)
            printBanner();

            // Step 1: Scan the classpath for all classes in the base package (and below)
            // This is like Spring's component scanning — it finds all your classes automatically.
            List<Class<?>> allClasses = scanClasses(basePackage);

            // Step 2: Separate the scanned classes into components and controllers
            List<Class<?>> components = new ArrayList<>();  // @Service classes (services, repos, etc.)
            List<Class<?>> controllers = new ArrayList<>(); // @RestController classes (HTTP endpoints)

            for (Class<?> clazz : allClasses) {
                // Check if the class has @Service annotation
                if (clazz.isAnnotationPresent(Service.class)) {
                    components.add(clazz);
                }
                // Check if the class has @RestController annotation
                if (clazz.isAnnotationPresent(RestController.class)) {
                    controllers.add(clazz);
                }
            }

            // Step 3: Register everything in the DI container
            // Combine components + controllers into one list — they all need to be managed beans
            List<Class<?>> allBeans = new ArrayList<>();
            allBeans.addAll(components);
            allBeans.addAll(controllers);

            // Create the container and register all beans
            // This instantiates each class and injects @Autowired dependencies
            Container container = new Container();
            container.register(allBeans.toArray(new Class<?>[0]));

            // Step 4: Build the router by scanning controller methods for @Get
            Router router = new Router();
            for (Class<?> controller : controllers) {
                // Get the controller instance from the container (with dependencies already injected)
                // and register its annotated methods as routes
                router.registerController(container.get(controller));
            }

            // Step 5: Start the embedded HTTP server
            WebServer webServer = new WebServer(router, port);
            webServer.start();

            // Print startup summary
            long elapsed = System.currentTimeMillis() - start;
            IO.println("  MiniSpring started in " + elapsed + "ms");
            IO.println("  Listening on http://localhost:" + port);
            IO.println("  Components registered: " + components.size());
            IO.println("  Controllers registered: " + controllers.size());
            IO.println();
        } catch (IOException e) {
            throw new RuntimeException("Failed to start MiniSpring", e);
        }
    }

    // Scans the classpath to find all .class files in the given package (and its sub-packages).
    // This is a simplified version of what Spring's ClassPathScanningCandidateComponentProvider does.
    private static List<Class<?>> scanClasses(String packageName) {
        List<Class<?>> classes = new ArrayList<>();
        // Convert package to path (e.g. "com.amigoscode" → "com/amigoscode")
        String path = packageName.replace('.', '/');

        try {
            // Use the classloader to find the directory on disk that contains these classes
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            URL resource = classLoader.getResource(path);
            if (resource != null) {
                // Convert the URL to a File and scan it recursively
                File dir = new File(resource.toURI());
                scanDirectory(dir, packageName, classes);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to scan classes", e);
        }
        return classes;
    }

    // Recursively scans a directory for .class files and loads them.
    private static void scanDirectory(File dir, String packageName, List<Class<?>> classes) {
        File[] files = dir.listFiles();
        if (files == null) return; // Empty or inaccessible directory

        for (File file : files) {
            if (file.isDirectory()) {
                // Recurse into subdirectories (sub-packages)
                scanDirectory(file, packageName + "." + file.getName(), classes);
            } else if (file.getName().endsWith(".class")) {
                // Found a .class file — convert filename to fully qualified class name
                // "UserService.class" → "com.amigoscode.app.UserService"
                String className = packageName + "." + file.getName().replace(".class", "");
                try {
                    // Load the class into the JVM using Class.forName()
                    classes.add(Class.forName(className));
                } catch (ClassNotFoundException ignored) {
                    // Class couldn't be loaded — skip it
                }
            }
        }
    }

    // Prints the MiniSpring ASCII art banner — because every framework needs one.
    private static void printBanner() {
        IO.println("""

                  __  __ _       _ ____             _
                 |  \\/  (_)_ __ (_) ___| _ __  _ __(_)_ __   __ _
                 | |\\/| | | '_ \\| \\___ \\| '_ \\| '__| | '_ \\ / _` |
                 | |  | | | | | | |___) | |_) | |  | | | | | (_| |
                 |_|  |_|_|_| |_|_|____/| .__/|_|  |_|_| |_|\\__, |
                                         |_|                 |___/
                """);
    }
}
