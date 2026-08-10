package com.amigoscode.app;

import com.amigoscode.framework.annotations.*;

import java.util.List;

// @RestController marks this class as an HTTP controller.
// The framework will scan it for @Get methods and register them as routes.
// @RequestMapping puts the base path here, on the controller, so every route below
// starts with /api/v1/users and the methods only declare what comes after it.
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    // final, because it's set once in the constructor and never changes
    private final UserService userService;

    // Constructor injection: the DI container sees this constructor needs a UserService,
    // creates that bean first, then passes it in here. Because this is the only constructor,
    // no @Autowired is needed — same rule as Spring 4.3+.
    // The win over field injection: the field can be final, and the object is never
    // half-built — you can't have a UserController without its UserService.
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // GET /api/v1/users → returns all users as a JSON array
    // The path comes entirely from @RequestMapping on the class
    @Get
    public List<User> getAllUsers() {
        return userService.findAll();
    }
}
