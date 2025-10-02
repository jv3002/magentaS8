CREATE DATABASE IF NOT EXISTS magenta;
USE magenta;

-- Tabla Movies
CREATE TABLE IF NOT EXISTS movies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL UNIQUE,
    genre VARCHAR(50) NOT NULL,
    duration_minutes INT NOT NULL CHECK(duration_minutes > 0),
    rating DECIMAL(3,1) NOT NULL CHECK(rating BETWEEN 0 AND 10),
    release_date DATE NOT NULL
);

-- Índices para búsquedas
CREATE INDEX idx_movies_genre ON movies(genre);
CREATE INDEX idx_movies_title ON movies(title);
CREATE INDEX idx_movies_release ON movies(release_date);

-- Poblamiento inicial de ejemplo
INSERT INTO movies (title, genre, duration_minutes, rating, release_date) VALUES
('The Shawshank Redemption', 'Drama', 142, 9.3, '1994-09-22'),
('The Godfather', 'Crime', 175, 9.2, '1972-03-24'),
('The Dark Knight', 'Action', 152, 9.0, '2008-07-18'),
('Pulp Fiction', 'Crime', 154, 8.9, '1994-10-14'),
('Forrest Gump', 'Drama', 142, 8.8, '1994-07-06');
