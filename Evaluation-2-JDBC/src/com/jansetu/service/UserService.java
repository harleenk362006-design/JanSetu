package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.repository.InMemoryUserRepository;
import com.jansetu.exception.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

public class UserService {

    private InMemoryUserRepository repo;

    public UserService(InMemoryUserRepository r) {
        repo = r;
    }

    public void register(Citizen c) throws Exception {
        if (repo.findByEmail(c.getEmail()) != null) {
            throw new DuplicateUserException("Email already registered");
        }
        repo.save(c);
    }

    public Officer registerOfficer(Officer o) throws Exception {
        if (repo.findByEmail(o.getEmail()) != null) {
            throw new DuplicateUserException("Officer email already exists");
        }
        repo.save(o);
        return o;
    }

    public User login(String email, String password) {
        User u = repo.findByEmail(email);
        if (u != null && u.getPassword().equals(hash(password))) {
            return u;
        }
        return null;
    }

    // Stream with lambdas: all officers of one department.
    public List<Officer> officers(String departmentId) {
        return repo.findAll().stream()
                .filter(u -> u instanceof Officer)
                .map(u -> (Officer) u)
                .filter(o -> o.getDepartmentId().equals(departmentId))
                .collect(Collectors.toList());
    }

    // Only the SHA-256 hash of a password is stored, never the password itself.
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
