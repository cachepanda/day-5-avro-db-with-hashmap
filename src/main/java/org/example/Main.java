package org.example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Column column1 = new Column("id", "INT");
        Column column2 = new Column("name", "STRING");
        List<Column> columns = List.of(column1, column2);
        Database db = new Database("user", columns);

        Map<String, Object> data1 = new HashMap<>();
        data1.put("id", 1);
        data1.put("name", "John Doe");
        db.set(data1);


        Map<String, Object> data2 = new HashMap<>();
        data2.put("id", 1);
        data2.put("name", "Peter");
        db.set(data2);

        db.get(1).ifPresent(data -> {
            System.out.println("Latest record for ID=1:");
            data.forEach((k, v) -> System.out.println(k + ": " + v));
        });

    }
}