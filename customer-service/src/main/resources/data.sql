-- INSERT IGNORE + ids fixes : relancer le service ne duplique pas les lignes.
INSERT IGNORE INTO customer (id, first_name, last_name, email) VALUES
  (1, 'Yassine', 'Iben-Brahim', 'yassine@example.fr'),
  (2, 'Marie', 'Dupont', 'marie.dupont@example.fr');
