-- INSERT IGNORE + ids fixes : relancer le service ne duplique pas les lignes.
INSERT IGNORE INTO stock_item (id, name, sku, quantity, price) VALUES
  (1, 'Clavier mecanique', 'KB-001', 10, 79.99),
  (2, 'Souris sans fil', 'MS-002', 5, 29.99),
  (3, 'Ecran 27 pouces', 'SC-003', 0, 199.99);
