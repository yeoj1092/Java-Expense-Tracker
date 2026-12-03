package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExpenseStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void returnsEmptyListWhenFileDoesNotExist() throws IOException {
        CsvExpenseStorage storage = new CsvExpenseStorage(tempDir.resolve("missing.csv"));

        assertTrue(storage.loadAll().isEmpty());
    }

    @Test
    void savesAndLoadsExpensesRoundTrip() throws IOException {
        Path csvFile = tempDir.resolve("expenses.csv");
        CsvExpenseStorage storage = new CsvExpenseStorage(csvFile);

        Expense coffee = new Expense(
                UUID.randomUUID(),
                "Coffee, oat milk",
                new BigDecimal("5.50"),
                Category.FOOD,
                LocalDate.of(2026, 11, 30)
        );
        Expense bus = new Expense(
                UUID.randomUUID(),
                "Bus fare",
                new BigDecimal("3.20"),
                Category.TRANSPORT,
                LocalDate.of(2026, 11, 29)
        );

        storage.saveAll(List.of(coffee, bus));
        List<Expense> loaded = storage.loadAll();

        assertEquals(2, loaded.size());
        assertEquals(coffee, loaded.get(0));
        assertEquals(bus, loaded.get(1));
    }
}