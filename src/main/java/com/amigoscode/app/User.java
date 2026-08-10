package com.amigoscode.app;

// A simple data carrier for a user — using a Java record (immutable, auto-generates
// constructor, getters, equals, hashCode, and toString).
// In a real app, this would map to a database table.
public record User(String id, String name, String email) {
}
