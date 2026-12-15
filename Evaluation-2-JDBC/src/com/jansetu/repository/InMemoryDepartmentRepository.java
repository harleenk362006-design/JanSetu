package com.jansetu.repository;

import com.jansetu.model.*;
import java.util.*;

public class InMemoryDepartmentRepository {

    private TreeMap<String, Department> data = new TreeMap<String, Department>();
    public synchronized void save(Department d) throws Exception {
        data.put(d.getId(), d);
    }

    public Department findById(String id) {
        return data.get(id);
    }

    public List<Department> findAll() {
        return new ArrayList<Department>(data.values());
    }

    public synchronized void delete(String id) throws Exception {
        data.remove(id);
    }
}
