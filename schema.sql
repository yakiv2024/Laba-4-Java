-- Таблиця для збереження всіх об'єктів ієрархії одягу
-- Поле type визначає конкретний клас: Clothes, Pants, Shirts, Jacket, Shoes
-- Поля окремих підкласів можуть бути NULL

CREATE TABLE IF NOT EXISTS clothes (
    id            SERIAL PRIMARY KEY,
    type          VARCHAR(20)    NOT NULL,
    name          VARCHAR(100)   NOT NULL,
    size          VARCHAR(20)    NOT NULL,
    price         NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    quantity      INTEGER        NOT NULL CHECK (quantity > 0),
    category      VARCHAR(20)    NOT NULL,
    fit           VARCHAR(50),
    sleeve_length VARCHAR(50),
    season        VARCHAR(50),
    waterproof    BOOLEAN,
    sole_material VARCHAR(50),
    has_laces     BOOLEAN,
    created_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT clothes_type_check
        CHECK (type IN ('Clothes', 'Pants', 'Shirts', 'Jacket', 'Shoes'))
);