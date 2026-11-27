package com.jansetu.repository;

import com.jansetu.model.*;
import java.util.*;

public class InMemoryFeedbackRepository {

    private ArrayList<Feedback> data = new ArrayList<Feedback>();
    public synchronized void save(Feedback f) throws Exception {
        data.add(f);
    }

    public Feedback findById(String id) {
        for (Feedback f : data) {
            if (f.getComplaintId().equals(id))return f;
        }
        return null;
    }

    public List<Feedback> findAll() {
        return new ArrayList<Feedback>(data);
    }

    public synchronized void delete(String id) throws Exception {
        for (Iterator<Feedback> it = data.iterator(); it.hasNext(); ) {
            if (it.next().getComplaintId().equals(id))it.remove();
        }
    }
}
