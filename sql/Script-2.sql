CREATE TABLE IF NOT EXISTS todos (
    id INT PRIMARY KEY,
    title VARCHAR(100) NOT NULL DEFAULT 'New todo',
    description VARCHAR(500),
    due_date DATE,
    completed BOOLEAN DEFAULT FALSE
    );

INSERT INTO todos (id, title, description)
VALUES (1, 'Dekorieren', 'Es ist nun endlich so weit! Mit dem 01. November wird es Zeit, zügig die Weihnachtsdekorationen auszupacken.');

SELECT description
FROM todos
WHERE description LIKE '%Weihnacht%';
