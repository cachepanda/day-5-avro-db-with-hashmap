package org.example;

import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;
import org.apache.avro.file.DataFileReader;
import org.apache.avro.file.DataFileWriter;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericDatumReader;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.io.DatumReader;
import org.apache.avro.io.DatumWriter;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Database {
    Schema schema;
    String name;
    String fileName;
    private Map<Object, Long> hashIndex = new HashMap<>();


    public Database(String name, List<Column> columns) {
        this.schema = buildSchema("person", columns);
        this.name = name;
        this.fileName = name + ".avro";
    }

    public Schema buildSchema(String table, List<Column> columns) {
        SchemaBuilder.FieldAssembler<Schema> assembler = SchemaBuilder.record(table).fields();
        for (Column column : columns) {
            assembler = assembler.name(column.name).type(column.type).noDefault();
        }
        return assembler.endRecord();
    }

    public void set(Map<String, Object> values) {
        GenericRecord row = new GenericData.Record(this.schema);
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            row.put(entry.getKey(), entry.getValue());
        }

        File file = new File(this.fileName);

        DatumWriter<GenericRecord> datumWriter = new GenericDatumWriter<>(schema);
        try (DataFileWriter<GenericRecord> dataFileWriter = new DataFileWriter<>(datumWriter)) {
            long posBeforeWrite = file.exists() ? file.length() : 0;

            if (file.exists()) {
                dataFileWriter.appendTo(file);
            } else {
                dataFileWriter.create(schema, file);
            }
            dataFileWriter.append(row);

            hashIndex.put(values.get("id"), posBeforeWrite);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Map<String, Object>> get(Integer id) {
        File file = new File(this.fileName);

        if (!hashIndex.containsKey(id)) {
            System.out.println("No record for id=" + id);
            return Optional.empty();
        }
        long pos = hashIndex.get(id);

        DatumReader<GenericRecord> datumReader = new GenericDatumReader<>();

        try (DataFileReader<GenericRecord> reader = new DataFileReader<>(file, datumReader)) {
            reader.seek(pos);
            GenericRecord rec = reader.next();

            Map<String, Object> result = new HashMap<>();
            for (Schema.Field field : schema.getFields()) {
                result.put(field.name(), rec.get(field.name()));
            }

            return Optional.of(result);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
