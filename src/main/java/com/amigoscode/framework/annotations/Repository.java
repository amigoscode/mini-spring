package com.amigoscode.framework.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Marks a class as a repository — equivalent to Spring's @Repository.
// Repositories handle data access operations and are typically used for database interactions.
// The framework will automatically create an instance of this class and manage its lifecycle.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Repository {
}
