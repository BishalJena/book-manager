import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Book {
    private String title;
    private String author;
    private BigDecimal userRating;
    private int reviews;
    private int price;
    private int year;
    private Genre genre;

    public Book(String title,
                String author,
                BigDecimal userRating,
                int reviews,
                int price,
                int year,
                Genre genre) {
        this.title = title;
        this.author = author;
        this.userRating = userRating == null ? null : userRating.setScale(1, RoundingMode.HALF_UP);
        this.reviews = reviews;
        this.price = price;
        this.year = year;
        this.genre = genre;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public BigDecimal getUserRating() { return userRating; }
    public void setUserRating(BigDecimal userRating) { this.userRating = userRating == null ? null : userRating.setScale(1, RoundingMode.HALF_UP); }

    public int getReviews() { return reviews; }
    public void setReviews(int reviews) { this.reviews = reviews; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public Genre getGenre() { return genre; }
    public void setGenre(Genre genre) { this.genre = genre; }

    public void printDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Title: ").append(title).append('\n');
        sb.append("Author: ").append(author).append('\n');
        sb.append("User Rating: ").append(userRating).append('\n');
        sb.append("Reviews: ").append(reviews).append('\n');
        sb.append("Price: $").append(price).append('\n');
        sb.append("Year: ").append(year).append('\n');
        sb.append("Genre: ").append(genre == null ? "" : genre.getDisplayName());
        System.out.println(sb.toString());
    }

    @Override
    public String toString() {
        return "Book{" +
                "title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", userRating=" + userRating +
                ", reviews=" + reviews +
                ", price=" + price +
                ", year=" + year +
                ", genre='" + (genre == null ? "" : genre.getDisplayName()) + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return Objects.equals(title, book.title) && Objects.equals(author, book.author) && Objects.equals(year, book.year);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, author, year);
    }

    public enum Genre {
        FICTION("Fiction"),
        NON_FICTION("Non fiction");

        private final String displayName;

        Genre(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }

        public static Genre fromString(String value) {
            if (value == null) { return null; }
            String normalized = value.trim().toLowerCase()
                    .replace('-', ' ')
                    .replace('_', ' ');
            if (normalized.contains("non") && normalized.contains("fiction")) {
                return NON_FICTION;
            }
            if (normalized.contains("fiction")) {
                return FICTION;
            }
            return null;
        }
    }
} 