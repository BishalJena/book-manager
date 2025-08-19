import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DatasetReader {
    public List<Book> read(Path csvPath) throws IOException {
        List<Book> books = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            boolean headerProcessed = false;
            while ((line = reader.readLine()) != null) {
                if (!headerProcessed) {
                    if (looksLikeHeader(line)) {
                        headerProcessed = true;
                        continue;
                    }
                    headerProcessed = true;
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> tokens = parseCsvLine(line);
                if (tokens.size() != 7) {
                    StringBuilder sb = new StringBuilder(line);
                    while (tokens.size() != 7) {
                        String cont = reader.readLine();
                        if (cont == null) break;
                        sb.append("\n").append(cont);
                        tokens = parseCsvLine(sb.toString());
                        if (sb.length() > 10000) break;
                    }
                }
                if (tokens.size() != 7) {
                    continue;
                }
                String title = tokens.get(0).trim();
                String author = tokens.get(1).trim();
                String ratingStr = tokens.get(2).trim();
                String reviewsStr = tokens.get(3).trim();
                String priceStr = tokens.get(4).trim();
                String yearStr = tokens.get(5).trim();
                String genreStr = tokens.get(6).trim();

                if (title.isEmpty() || author.isEmpty()) { continue; }

                BigDecimal rating = null;
                try {
                    if (!ratingStr.isEmpty()) {
                        rating = new BigDecimal(ratingStr).setScale(1, RoundingMode.HALF_UP);
                    }
                } catch (NumberFormatException ignored) {}

                int reviews = parseIntSafe(reviewsStr);
                int price = parseIntSafe(priceStr);
                int year = parseIntSafe(yearStr);
                Book.Genre genre = Book.Genre.fromString(genreStr);

                books.add(new Book(title, author, rating, reviews, price, year, genre));
            }
        }
        return books;
    }

    private boolean looksLikeHeader(String line) {
        String l = line.replace("\uFEFF", "").trim().toLowerCase();
        return l.startsWith("name,author,user rating,reviews,price,year,genre");
    }

    private int parseIntSafe(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }

    private List<String> parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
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
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        tokens.add(current.toString());
        return tokens;
    }
} 