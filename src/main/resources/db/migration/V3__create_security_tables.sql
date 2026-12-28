CREATE TABLE users (
                       username VARCHAR(50) PRIMARY KEY,
                       password VARCHAR(255) NOT NULL,
                       enabled BOOLEAN NOT NULL
);

CREATE TABLE authorities (
                             username VARCHAR(50) NOT NULL,
                             authority VARCHAR(50) NOT NULL,
                             PRIMARY KEY (username, authority),
                             FOREIGN KEY (username) REFERENCES users(username)
);

INSERT INTO users (username, password, enabled)
VALUES ('user', '{bcrypt}$2a$10$Ih7RHgRcyLa0KYU3bMZSdu9B4cdRgAaO7V9D7lMslNxTCJ.rGNRbe', TRUE);

INSERT INTO authorities (username, authority)
VALUES ('user', 'ROLE_USER');