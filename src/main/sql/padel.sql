drop table if exists users;
drop table if exists clubs;
drop table if exists courts;
drop table if exists rentals;

create table users(
    uid int primary key,
    name varchar(80),
    email varchar(255) unique
);

create table clubs(
    cid int primary key,
    name varchar(80) unique,
    owner int references users(uid)
);

create table courts(
    crid int primary key,
    name varchar(80),
    club int references clubs(cid)
);

create table rentals(
    rid int primary key,
    date date,
    duration int,
    user int references users(uid),
    court int references courts(crid)
);