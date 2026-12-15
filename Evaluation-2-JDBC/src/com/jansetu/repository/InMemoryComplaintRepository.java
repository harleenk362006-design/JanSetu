package com.jansetu.repository;

import com.jansetu.model.*;
import java.util.*;

public class InMemoryComplaintRepository {

    private HashMap<String, Complaint> data = new HashMap<String, Complaint>();
    public synchronized void save(Complaint c) throws Exception {
        data.put(c.getId(), c);
    }

    public Complaint findById(String id) {
        return data.get(id);
    }

    public List<Complaint> findAll() {
        return new ArrayList<Complaint>(data.values());
    }

    public synchronized void delete(String id) throws Exception {
        data.remove(id);
    }
}
