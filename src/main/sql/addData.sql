SELECT COUNT(*) FROM clubs;
delete from clubs where cid = 1;

-- Verificar a integridade da relação
SELECT c.cid, c.name, c.owner, u.uid
FROM clubs c
         LEFT JOIN users u ON c.owner = u.uid;

