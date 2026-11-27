package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.repository.InMemoryUserRepository;
import com.jansetu.exception.*;

public class UserService {

    private InMemoryUserRepository repo;

    public UserService(InMemoryUserRepository r) {
        repo = r;
    }

    public void register(Citizen c) throws Exception {
        if (repo.findByEmail(c.getEmail()) != null) {
            throw new DuplicateComplaintException("Email already registered");
        }
        repo.save(c);
    }

    public Officer registerOfficer(Officer o) throws Exception {
        if (repo.findByEmail(o.getEmail()) != null) {
            throw new DuplicateComplaintException("Officer email already exists");
        }
        repo.save(o);
        return o;
    }

    public User login(String email, String password) {
        User u = repo.findByEmail(email);
        if (u != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }

    public Officer findAvailable(String dept) {
        for (User u : repo.findAll()) {
            if (u instanceof Officer) {
                Officer o = (Officer) u;
                if (o.isAvailable() && o.getDepartmentId().equals(dept)) {
                    return o;
                }
            }
        }
        return null;
    }

    public Officer find(String id) throws UserNotFoundException {
        User u = repo.findById(id);
        if (!(u instanceof Officer)) {
            throw new UserNotFoundException("Officer not found");
        }
        return (Officer) u;
    }
}
