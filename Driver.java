import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class Driver {
    public static void main(String[] args) throws Exception {
        if (args.length >= 2) {
            Path csvPath = Path.of(args[0]);
            DatasetReader reader = new DatasetReader();
            List<Book> books = reader.read(csvPath);

            String command = args[1].toLowerCase();
            switch (command) {
                case "authors": {
                    for (String a : getAllAuthors(books)) {
                        System.out.println(a);
                    }
                    break;
                }
                case "count": {
                    String author = readOption(args, "--author");
                    if (author == null) {
                        System.err.println("Missing --author option.");
                        printHelpAndExit();
                    }
                    System.out.println(countBooksByAuthor(books, author));
                    break;
                }
                case "titles": {
                    String author = readOption(args, "--author");
                    if (author == null) {
                        System.err.println("Missing --author option.");
                        printHelpAndExit();
                    }
                    for (String t : getBookTitlesByAuthor(books, author)) {
                        System.out.println(t);
                    }
                    break;
                }
                case "rating": {
                    String value = readOption(args, "--value");
                    if (value == null) {
                        System.err.println("Missing --value option.");
                        printHelpAndExit();
                    }
                    BigDecimal rating = new BigDecimal(value);
                    for (Book b : getBooksByExactUserRating(books, rating)) {
                        System.out.println(b.getTitle());
                    }
                    break;
                }
                case "prices": {
                    String author = readOption(args, "--author");
                    if (author == null) {
                        System.err.println("Missing --author option.");
                        printHelpAndExit();
                    }
                    for (Book b : getBooksByAuthor(books, author)) {
                        System.out.println(b.getTitle() + " - $" + b.getPrice());
                    }
                    break;
                }
                case "list": {
                    for (Book b : books) {
                        b.printDetails();
                        System.out.println();
                    }
                    break;
                }
                default:
                    System.err.println("Unknown command: " + command);
                    printHelpAndExit();
            }
            return;
        }

        // Interactive mode
        Scanner scanner = new Scanner(System.in);
        Path csvPath;
        if (args.length == 1) {
            csvPath = Path.of(args[0]);
        } else {
            System.out.print("Enter path to dataset CSV (default: dataset.csv): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) input = "dataset.csv";
            csvPath = Path.of(input);
        }
        if (!Files.exists(csvPath)) {
            System.err.println("CSV file not found: " + csvPath.toAbsolutePath());
            return;
        }
        DatasetReader reader = new DatasetReader();
        List<Book> books = reader.read(csvPath);

        while (true) {
            printMenu();
            System.out.print("Select an option (0-5): ");
            String choiceStr = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (Exception e) {
                System.out.println("Invalid choice.\n");
                continue;
            }
            switch (choice) {
                case 0:
                    System.out.println("Goodbye.");
                    return;
                case 1: {
                    System.out.print("Enter author name: ");
                    String author = scanner.nextLine();
                    System.out.println(countBooksByAuthor(books, author));
                    break;
                }
                case 2: {
                    for (String a : getAllAuthors(books)) {
                        System.out.println(a);
                    }
                    break;
                }
                case 3: {
                    System.out.print("Enter author name: ");
                    String author = scanner.nextLine();
                    for (String t : getBookTitlesByAuthor(books, author)) {
                        System.out.println(t);
                    }
                    break;
                }
                case 4: {
                    System.out.print("Enter rating (e.g., 4.7): ");
                    String v = scanner.nextLine().trim();
                    try {
                        BigDecimal rating = new BigDecimal(v);
                        for (Book b : getBooksByExactUserRating(books, rating)) {
                            System.out.println(b.getTitle());
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid rating.\n");
                    }
                    break;
                }
                case 5: {
                    System.out.print("Enter author name: ");
                    String author = scanner.nextLine();
                    for (Book b : getBooksByAuthor(books, author)) {
                        System.out.println(b.getTitle() + " - $" + b.getPrice());
                    }
                    break;
                }
                default:
                    System.out.println("Please enter a number between 0 and 5.\n");
            }
            System.out.println();
        }
    }

    private static int countBooksByAuthor(List<Book> books, String author) {
        return (int) books.stream()
                .filter(b -> b.getAuthor() != null && b.getAuthor().equalsIgnoreCase(author))
                .count();
    }

    private static Set<String> getAllAuthors(List<Book> books) {
        return books.stream()
                .map(Book::getAuthor)
                .filter(a -> a != null && !a.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static List<String> getBookTitlesByAuthor(List<Book> books, String author) {
        return books.stream()
                .filter(b -> b.getAuthor() != null && b.getAuthor().equalsIgnoreCase(author))
                .map(Book::getTitle)
                .collect(Collectors.toList());
    }

    private static List<Book> getBooksByExactUserRating(List<Book> books, BigDecimal rating) {
        return books.stream()
                .filter(b -> b.getUserRating() != null && b.getUserRating().compareTo(rating) == 0)
                .sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    private static List<Book> getBooksByAuthor(List<Book> books, String author) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getAuthor() != null && b.getAuthor().equalsIgnoreCase(author)) {
                result.add(b);
            }
        }
        return result;
    }

    private static String readOption(String[] args, String key) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equalsIgnoreCase(key)) {
                return args[i + 1];
            }
        }
        return null;
    }

    private static void printMenu() {
        System.out.println("Select a task:");
        System.out.println("1) Total number of books by an author");
        System.out.println("2) All the authors in the dataset");
        System.out.println("3) Names of all the books by an author");
        System.out.println("4) Classify with a user rating");
        System.out.println("5) Price of all the books by an author");
        System.out.println("0) Exit");
    }

    private static void printHelpAndExit() {
        System.out.println("Usage: java Driver <path_to_csv> <command> [options]\n" +
                "Commands:\n" +
                "  authors                                   # list all authors\n" +
                "  count   --author <Author Name>            # total number of books by an author\n" +
                "  titles  --author <Author Name>            # names of all books by an author\n" +
                "  rating  --value <rating e.g. 4.7>         # list books with exact user rating\n" +
                "  prices  --author <Author Name>            # names and prices of all books by the author\n" +
                "  list                                      # print all books with details\n" +
                "If fewer than 2 args are provided, the app starts an interactive menu.");
        System.exit(1);
    }
} 