package org.example;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CsvExpenseStorage {
    private static final String HEADER = "id,description,amount,category,date";
    private final Path filePath;

    public CsvExpenseStorage(Path filePath){
        this.filePath = filePath;
    }

    public void saveAll(List<Expense> expenses) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for(Expense expense : expenses){
            lines.add(String.join(",",
                    expense.id().toString(),
                    escapeCsv(expense.description()),
                    expense.amount().toPlainString(),
                    expense.category().name(),
                    expense.date().toString()
            ));
        }

        Path parent = filePath.getParent();
        if (parent != null){
            Files.createDirectories(parent);
        }
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    public List<Expense> loadAll() throws IOException {
        if(Files.notExists(filePath)){
            return List.of();
        }

        List<String> lines = Files.readAllLines(filePath,StandardCharsets.UTF_8);
        List<Expense> loaded = new ArrayList<>();

        for(int i = 0; i < lines.size(); i++){
            String line = lines.get(i).trim();
            if(line.isEmpty() || (i == 0 && line.equals(HEADER))){
                continue;
            }
            loaded.add(parseLine(line));
        }
        return List.copyOf(loaded);
    }

    private Expense parseLine(String line){
        List<String> parts = splitCsvLine(line);
        if (parts.size() != 5) {
            throw new IllegalArgumentException("Malformed CSV row: " + line);
        }
        UUID id = UUID.fromString(parts.get(0).trim());
        String description = parts.get(1);
        BigDecimal amount = new BigDecimal(parts.get(2).trim());
        Category category = Category.valueOf(parts.get(3).trim());
        LocalDate date = LocalDate.parse(parts.get(4).trim());
        return new Expense(id, description, amount, category, date);
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private List<String> splitCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

}