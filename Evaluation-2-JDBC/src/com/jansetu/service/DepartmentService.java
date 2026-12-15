package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.enums.*;
import com.jansetu.repository.InMemoryDepartmentRepository;
import com.jansetu.exception.*;
import java.util.*;

public class DepartmentService {

    private InMemoryDepartmentRepository repo;
    public DepartmentService(InMemoryDepartmentRepository r) {
        repo = r;
    }

    public void seed() throws Exception {
        if (repo.findAll().size()>0) {
            return;
        }
        repo.save(new Department("D01", "Public Works", DepartmentType.PUBLIC_WORKS));
        repo.save(new Department("D02", "Water Supply", DepartmentType.WATER));
        repo.save(new Department("D03", "Sanitation", DepartmentType.SANITATION));
        repo.save(new Department("D04", "Electricity", DepartmentType.ELECTRICITY));
    }

    public String departmentFor(ComplaintCategory c) {
        switch (c) {
            case ROAD:return "D01";
            case WATER:return "D02";
            case DRAINAGE:return "D03";
            case WASTE:return "D03";
            default:return "D04";
        }
    }

    public Department get(String id) throws DepartmentNotFoundException {
        Department d = repo.findById(id);
        if (d == null) {
            throw new DepartmentNotFoundException("Department not found");
        }
        return d;
    }

    public void list() {
        for (Department d : repo.findAll()) {
            System.out.println(d);
        }
    }
}
