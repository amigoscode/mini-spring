package com.amigoscode.app;

import com.amigoscode.framework.annotations.Service;

import java.util.List;
import java.util.UUID;

// @Service tells our framework to manage this class — create an instance and make it
// available for injection. This is the same as Spring's @Component or @Service.
@Service
public class UserService {

    // In-memory storage — a simple list of users, pre-seeded with some data
    private final List<User> users = List.of(
            new User(UUID.randomUUID().toString(), "Amigos", "amigos@code.com"),
            new User(UUID.randomUUID().toString(), "John", "john@code.com"),
            new User(UUID.randomUUID().toString(), "Jane", "jane@code.com")
    );

    // Returns all users
    public List<User> findAll() {
        return users;
    }
}
