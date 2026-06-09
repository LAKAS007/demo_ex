INSERT OR IGNORE INTO Role (id, name) VALUES (1, 'Администратор'), (2, 'Менеджер'), (3, 'Клиент');

INSERT OR IGNORE INTO Users (login, password, full_name, role_id) VALUES
  ('admin',   'admin123',   'Иванов Иван Иванович',      1),
  ('manager', 'manager123', 'Петров Пётр Петрович',      2),
  ('client',  'client123',  'Сидоров Сидор Сидорович',   3);

INSERT OR IGNORE INTO Category (name) VALUES
  ('Краски и лаки'), ('Сухие смеси'), ('Крепёж'), ('Электроинструмент'), ('Изоляция');

INSERT OR IGNORE INTO Manufacturer (name) VALUES
  ('Tikkurila'), ('Knauf'), ('Bosch'), ('Makita'), ('Ceresit');

INSERT OR IGNORE INTO Supplier (name) VALUES
  ('СтройОптТорг'), ('БазисГрупп'), ('РемонтПлюс');

INSERT OR IGNORE INTO Unit (name) VALUES
  ('шт'), ('кг'), ('л'), ('м'), ('м2');

INSERT INTO Product (name, description, category_id, manufacturer_id, supplier_id, unit_id, price, stock_qty, discount, image_path) VALUES
  ('Краска интерьерная белая 5л', 'Водоэмульсионная краска для стен и потолков', 1, 1, 1, 3, 1899.50, 42, 0,  NULL),
  ('Шпаклёвка финишная 25кг',     'Сухая смесь для финишной отделки',             2, 2, 2, 2, 749.00,  15, 15, NULL),
  ('Саморезы 4х70 мм (упак.)',    'Универсальные саморезы по дереву',             3, 3, 1, 1, 320.00,  0,  0,  NULL),
  ('Перфоратор SDS-Plus 800Вт',   'Перфоратор с патроном SDS-Plus',               4, 3, 3, 1, 8990.00, 6,  20, NULL),
  ('Минвата 50мм рулон',          'Тепло- и звукоизоляция',                       5, 2, 2, 5, 1450.00, 30, 5,  NULL),
  ('Болгарка 125мм 900Вт',        'Угловая шлифмашина',                           4, 4, 3, 1, 4590.00, 12, 0,  NULL),
  ('Грунтовка глубокого проник. 10л', 'Универсальная акриловая грунтовка',        1, 5, 1, 3, 990.00,  25, 13, NULL),
  ('Цемент М500 50кг',            'Портландцемент общестроительный',              2, 2, 2, 2, 520.00,  100,0,  NULL);
