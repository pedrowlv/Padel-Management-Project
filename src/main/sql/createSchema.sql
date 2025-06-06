drop table if exists rentals;
drop table if exists courts;
drop table if exists clubs;
drop table if exists users;



CREATE TABLE users (
    uid SERIAL PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE ,
    email VARCHAR(255) NOT NULL UNIQUE,
    token VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE clubs (
    cid SERIAL PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    owner INT NOT NULL,
    FOREIGN KEY (owner) REFERENCES users(uid)
);

CREATE TABLE courts (
    crid SERIAL PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    club INT NOT NULL,
    FOREIGN KEY (club) REFERENCES clubs(cid)
);

CREATE TABLE rentals (
    rid SERIAL PRIMARY KEY,
    date varchar(10) NOT NULL,
    startTime INT NOT NULL,
    endTime INT NOT NULL,
    user_id INT NOT NULL,
    court_id INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(uid),
    FOREIGN KEY (court_id) REFERENCES courts(crid)
);