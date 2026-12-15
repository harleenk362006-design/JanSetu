package com.jansetu.util;

import com.jansetu.model.*;
import com.jansetu.enums.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/* CSV export/import, backup and word count. */
public class FileService {

    private static final String HEADER = "id,citizenId,category,priority,title,description,"
            + "house,area,city,state,pincode";

    private final String file;

    public FileService(String file) {
        this.file = file;
    }

    public void exportCsv(List<? extends Complaint> complaints) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(HEADER + "\n");
            for (Complaint c : complaints) {
                Address a = c.getAddress();
                writer.write(String.join(",", c.getId(), c.getCitizenId(), c.getCategory().name(),
                        c.getPriority().name(), clean(c.getTitle()), clean(c.getDescription()),
                        clean(a.getHouse()), clean(a.getArea()), clean(a.getCity()),
                        clean(a.getState()), clean(a.getPincode())) + "\n");
            }
        }
    }

    // Reads rows back into objects. A wrong row is reported and skipped.
    public List<Complaint> importCsv() throws IOException {
        List<Complaint> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine();   // header
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] v = line.split(",", -1);
                try {
                    if (v.length != 11 || !v[0].matches("C\\d{1,8}")) {
                        throw new IllegalArgumentException("wrong columns or ID");
                    }
                    Complaint c = new Complaint(v[0], v[1], v[4], v[5], ComplaintCategory.valueOf(v[2]),
                            new Address(v[6], v[7], v[8], v[9], v[10]));
                    c.setPriority(Priority.valueOf(v[3]));
                    list.add(c);
                } catch (IllegalArgumentException e) {
                    System.out.println("Skipped line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return list;
    }

    // Byte streams: exact copy of the CSV file.
    public void backup() throws IOException {
        try (FileInputStream in = new FileInputStream(file);
             FileOutputStream out = new FileOutputStream(file + ".bak")) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }
        }
    }

    public int countWords() throws IOException {
        int words = 0;
        try (FileReader reader = new FileReader(file)) {
            StreamTokenizer tokenizer = new StreamTokenizer(reader);
            while (tokenizer.nextToken() != StreamTokenizer.TT_EOF) {
                if (tokenizer.ttype == StreamTokenizer.TT_WORD) {
                    words++;
                }
            }
        }
        return words;
    }

    private String clean(String value) {
        return value == null ? "" : value.replace(",", ";");
    }
}
