CREATE TABLE IF NOT EXISTS music (
    id UUID PRIMARY KEY,
    titre VARCHAR(255) NOT NULL,
    artiste VARCHAR(255) NOT NULL,
    genre VARCHAR(255) NOT NULL,
    url_audio VARCHAR(2048) NOT NULL
);

CREATE TABLE IF NOT EXISTS playlist (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS playlist_morceau (
    playlist_id UUID NOT NULL REFERENCES playlist(id) ON DELETE CASCADE,
    morceau_id UUID NOT NULL REFERENCES music(id),
    position INTEGER NOT NULL,
    PRIMARY KEY (playlist_id, position),
    -- A reorder can temporarily swap IDs between rows before the transaction commits.
    UNIQUE (playlist_id, morceau_id) DEFERRABLE INITIALLY DEFERRED
);
