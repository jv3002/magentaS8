package magenta.model;

import java.time.LocalDate;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private int durationMinutes;
    private double rating;
    private LocalDate releaseDate;

    public Movie(int id, String title, String genre, int durationMinutes, double rating, LocalDate releaseDate) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
        this.rating = rating;
        this.releaseDate = releaseDate;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getRating() { return rating; }
    public LocalDate getReleaseDate() { return releaseDate; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public void setRating(double rating) { this.rating = rating; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
}
