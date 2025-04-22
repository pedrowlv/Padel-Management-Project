SELECT COUNT(*) FROM clubs;
delete from clubs where cid = 1;

-- Verificar a integridade da relação
SELECT c.cid, c.name, c.owner, u.uid
FROM clubs c
         LEFT JOIN users u ON c.owner = u.uid;


DELETE FROM rentals;
ALTER SEQUENCE rentals_rid_seq RESTART WITH 1;

DELETE FROM courts;
ALTER SEQUENCE courts_crid_seq RESTART WITH 1;

DELETE FROM clubs;
ALTER SEQUENCE clubs_cid_seq RESTART WITH 1;

DELETE FROM users;
ALTER SEQUENCE users_uid_seq RESTART WITH 1;