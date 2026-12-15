package com.jansetu.util;

import com.jansetu.exception.InvalidInputException;

public class InputValidator {

    public static void required(String s, String field) throws InvalidInputException {
        if (s == null || s.trim().isEmpty()) {
            throw new InvalidInputException(field+" is required");
        }
    }

    public static void email(String s) throws InvalidInputException {
        if (s == null || s.length() > 100 || !s.matches("[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+")) {
            throw new InvalidInputException("Invalid email");
        }
    }

    public static void phone(String s) throws InvalidInputException {
        if (s == null || !s.matches("\\d{10}")) {
            throw new InvalidInputException("Phone must have 10 digits");
        }
    }

    public static void rating(int r) throws InvalidInputException {
        if (r<1 || r>5) {
            throw new InvalidInputException("Rating must be 1-5");
        }
    }

    public static void maxLength(String s, int max, String field) throws InvalidInputException {
        required(s, field);
        if (s.length() > max) {
            throw new InvalidInputException(field + " can have at most " + max + " characters");
        }
    }
}
