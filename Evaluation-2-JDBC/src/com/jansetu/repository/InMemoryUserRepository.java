package com.jansetu.repository;

import com.jansetu.model.*;
import java.util.*;

public class InMemoryUserRepository {

    private LinkedHashMap<String, User> data = new LinkedHashMap<String, User>();
    public synchronized void save(User u) throws Exception {
        data.put(u.getId(), u);
    }

    public User findById(String id) {
        return data.get(id);
    }

    public User findByEmail(String e) {
        for (User u : data.values()) {
            if (u.getEmail().equalsIgnoreCase(e))return u;
        }
        return null;
    }

    public List<User> findAll() {
        return new ArrayList<User>(data.values());
    }

    public synchronized void delete(String id) throws Exception {
        data.remove(id);
    }
}
