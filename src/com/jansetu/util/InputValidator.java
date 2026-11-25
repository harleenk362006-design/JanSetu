package com.jansetu.util;

import com.jansetu.exception.InvalidInputException;

public class InputValidator {

    public static void required(String s, String field) throws InvalidInputException {
        if (s == null || s.trim().isEmpty()) {
            throw new InvalidInputException(field+" is required");
        }
    }

    public static void email(String s) throws InvalidInputException {
        if (s == null || !s.contains("@") || !s.contains(".")) {
            throw new InvalidInputException("Invalid email");
        }
    }

    public static void phone(String s) throws InvalidInputException {
        if (s == null || s.length() != 10) {
            throw new InvalidInputException("Phone must have 10 digits");
        }
    }

    public static void rating(int r) throws InvalidInputException {
        if (r<1 || r>5) {
            throw new InvalidInputException("Rating must be 1-5");
        }
    }
}
