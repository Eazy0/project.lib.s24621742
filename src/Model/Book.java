package Model;

public class Book {
    private String author;
    private String title;
    private String genre;
    private String shortDescription;
    private int year;
    private String keyWords;
    private float rating;
    private int uniqueId;

    public Book(String author, String title, String genre, String shortDescription, int year, String keyWords, float rating, int uniqueId) {
        this.author = author;
        this.title = title;
        this.genre = genre;
        this.shortDescription = shortDescription;
        this.year = year;
        this.keyWords = keyWords;
        this.rating = rating;
        this.uniqueId = uniqueId;
    }

    public String getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public int getYear() {
        return year;
    }

    public String getKeyWords() {
        return keyWords;
    }

    public float getRating() {
        return rating;
    }

    public int getUniqueId() {
        return uniqueId;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setKeyWords(String keyWords) {
        this.keyWords = keyWords;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public void setUniqueId(int uniqueID) {
        this.uniqueId = uniqueID;
    }
}
