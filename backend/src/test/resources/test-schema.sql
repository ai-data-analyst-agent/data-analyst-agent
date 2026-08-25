CREATE TABLE artist (
    artist_id INTEGER PRIMARY KEY,
    name VARCHAR(120)
);

CREATE TABLE genre (
    genre_id INTEGER PRIMARY KEY,
    name VARCHAR(120)
);

CREATE TABLE album (
    album_id INTEGER PRIMARY KEY,
    title VARCHAR(160),
    artist_id INTEGER REFERENCES artist(artist_id)
);

CREATE TABLE track (
    track_id INTEGER PRIMARY KEY,
    name VARCHAR(200),
    album_id INTEGER REFERENCES album(album_id),
    genre_id INTEGER REFERENCES genre(genre_id)
);

INSERT INTO artist (artist_id, name) VALUES
    (1, 'AC/DC'), (2, 'Miles Davis'), (3, 'Daft Punk');

INSERT INTO genre (genre_id, name) VALUES
    (1, 'Rock'), (2, 'Jazz');

INSERT INTO album (album_id, title, artist_id) VALUES
    (1, 'Back in Black', 1), (2, 'Kind of Blue', 2), (3, 'Discovery', 3);

INSERT INTO track (track_id, name, album_id, genre_id) VALUES
    (1, 'Hells Bells', 1, 1),
    (2, 'Shoot to Thrill', 1, 1),
    (3, 'So What', 2, 2),
    (4, 'One More Time', 3, 1);
