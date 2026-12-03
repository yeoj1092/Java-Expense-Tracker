package org.example;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import java.util.Scanner;


public class Main {
    private static final ExpenseService service = new ExpenseService();

    private static final Path DATA_FILE = Path.of("data", "expenses.csv");
    private static final CsvExpenseStorage storage = new CsvExpenseStorage(DATA_FILE);
        public static void main(String[] args){
            try(Scanner scanner = new Scanner(System.in)){
                boolean running = true;
                loadSavedExpenses();
                while(running){
                    printMenu();
                    String choice = scanner.nextLine().trim();

                    switch(choice){
                        case "1" -> handleAddExpense(scanner);
                        case "2" -> handleListExpense();
                        case "3" -> handleFilterByCategory(scanner);
                        case "4" -> handleTotalsMenu(scanner);
                        case "5" -> handleUpdateAmount(scanner);
                        case "6" -> handleDeleteExpense(scanner);
                        case "0" -> {
                            running = false;
                            System.out.println("Goodbye!");
                        }
                        default -> System.out.println("Invalid option. Please choose 0-6.");
                    }
                    System.out.println();
                }
            }
        }
        private static void printMenu(){
            System.out.println("=== Expense Tracker ===");
            System.out.println("1. Add expense");
            System.out.println("2. View all expenses");
            System.out.println("3. Filter by category");
            System.out.println("4. View totals (overall / category / month)");
            System.out.println("5. Update expense amount");
            System.out.println("6. Delete expense");
            System.out.println("0. Exit");
            System.out.print("Select an option. ");
       }
       private static void handleAddExpense(Scanner scanner){
            System.out.print("Description:  ");
            String description = scanner.nextLine().trim();

            BigDecimal amount = readBigDecimal(scanner, "Amount (e.g. 5.50): ");
            Category category = readCategory(scanner);
            LocalDate date = readOptionalDate(scanner, "Date (YYYY-MM-DD, blank for today): ");

            Expense expense = new Expense(UUID.randomUUID(), description, amount, category, date);
            service.addExpense(expense);
            saveExpenses();
            System.out.println("Added: "+ expense);
       }
       private static void handleListExpense(){
            List<Expense> expenses = service.getAllExpenses();
            if(expenses.isEmpty()){
                System.out.println("No expenses recorded yet.");
                return;
            }
            expenses.forEach(System.out::println);
       }


    private static BigDecimal readBigDecimal(Scanner scanner, String prompt) {
        while(true){
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try{
                return new BigDecimal(input);
            }catch (NumberFormatException e){
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static Category readCategory(Scanner scanner) {
        while(true){
            System.out.print("Category (FOOD, TRANSPORT, UTILITIES, ENTERTAINMENT, OTHER): ");
            String input = scanner.nextLine().trim().toUpperCase();
            try{
                return Category.valueOf(input);
            }catch(IllegalArgumentException e){
                System.out.println("Invalid category. Try again.");
            }
        }
    }
    private static LocalDate readOptionalDate(Scanner scanner, String prompt){
            while(true){
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                if(input.isEmpty()){
                    return LocalDate.now();
                }
                try{
                    return LocalDate.parse(input);
                }catch(DateTimeParseException e ){
                    System.out.println("Invalid date format. Use YYYY-MM-DD or leave blank.");
                }
            }
    }

    private static void handleFilterByCategory(Scanner scanner){
            Category category = readCategory(scanner);
            List<Expense> matches = service.findByCategory(category);

            if(matches.isEmpty()){
                System.out.println("No expenses found for category " + category + ".");
                return;
            }
            System.out.println("Expenses in " + category + ".");
            matches.forEach(System.out::println);
    }

    private static void handleTotalsMenu(Scanner scanner){
        System.out.println("Totals options:");
        System.out.println("1. Overall total");
        System.out.println("2. Category total");
        System.out.println("3. Monthly total (YYYY-MM)");
        System.out.print("Choose a total view: ");
        String choice = scanner.nextLine().trim();

        switch(choice){
            case "1" -> System.out.println("Overall total: " + service.totalAmount());
            case "2" -> {
                Category category = readCategory(scanner);
                System.out.println(category + " total: " + service.totalByCategory(category));
            }
            case "3" -> {
                YearMonth month = readYearMonth(scanner, "Enter month (YYYY-MM): ");
                System.out.println("Total for " + month + ": " + service.totalByMonth(month));
            }
            default -> System.out.println("Invalid totals option.");
        }
    }

    private static YearMonth readYearMonth(Scanner scanner, String prompt){
        while(true){
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try{
                return YearMonth.parse(input);
            }catch (DateTimeParseException e){
                System.out.println("invalid format. Use YYYY-MM (for example, 2026-11).");
            }
        }
    }

    private static void handleUpdateAmount(Scanner scanner){
        UUID id = readUuid(scanner, "Enter expense ID to update: ");
        BigDecimal newAmount= readBigDecimal(scanner, "Enter new amount: ");

        try {
            boolean updated = service.updateAmount(id, newAmount);
            if(updated){
                saveExpenses();
                System.out.println("Expense updated.");
            }else{
                System.out.println("No expense found with ID: " + id);
            }
        }catch (IllegalArgumentException e){
            System.out.println("Invalid amount: "+ e.getMessage());
        }
    }

    private static void handleDeleteExpense(Scanner scanner){
            UUID id = readUuid(scanner, "Enter expense ID to delete: ");

            boolean removed = service.removeExpense(id);
            if(removed){
                saveExpenses();
                System.out.println("Expense deleted.");
            }else{
                System.out.println("No expense found with ID: " + id);
            }
    }

    private static UUID readUuid(Scanner scanner, String prompt) {
        while(true){
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try{
                return UUID.fromString(input);
            }catch (IllegalArgumentException e){
                System.out.println("Invalid UUID format. Please try again.");
            }
        }
    }

    private static void loadSavedExpenses() {
        try {
            List<Expense> saved = storage.loadAll();
            saved.forEach(service::addExpense);
            if (!saved.isEmpty()) {
                System.out.println("Loaded " + saved.size() + " saved expense(s).");
            }
        } catch (IOException e) {
            System.out.println("Could not load saved expenses: " + e.getMessage());
        }
    }

    private static void saveExpenses() {
        try {
            storage.saveAll(service.getAllExpenses());
        } catch (IOException e) {
            System.out.println("Could not save expenses: " + e.getMessage());
        }
    }



}