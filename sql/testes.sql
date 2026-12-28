-- MySQL 8. Uma base independente preserva o banco da Etapa 4.
CREATE DATABASE IF NOT EXISTS nutricionistas_etapa6_testes CHARACTER SET utf8mb4;
USE nutricionistas_etapa6_testes;

CREATE TABLE IF NOT EXISTS alimentos (
    id INT PRIMARY KEY CHECK (id > 0),
    nome VARCHAR(100) NOT NULL,
    categoria VARCHAR(80) NOT NULL,
    unidade VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cardapios (
    id INT PRIMARY KEY CHECK (id > 0),
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS itens_cardapio (
    seq BIGINT AUTO_INCREMENT PRIMARY KEY,
    cardapio_id INT NOT NULL,
    alimento_id INT NOT NULL,
    per_capita DECIMAL(10,3) NOT NULL CHECK (per_capita > 0),
    UNIQUE (cardapio_id, alimento_id),
    FOREIGN KEY (cardapio_id) REFERENCES cardapios(id),
    FOREIGN KEY (alimento_id) REFERENCES alimentos(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedidos (
    seq BIGINT AUTO_INCREMENT PRIMARY KEY,
    id CHAR(36) NOT NULL UNIQUE,
    cardapio_id INT NOT NULL,
    pessoas INT NOT NULL CHECK (pessoas > 0),
    data_pedido DATE NOT NULL,
    FOREIGN KEY (cardapio_id) REFERENCES cardapios(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS itens_pedido (
    seq BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id CHAR(36) NOT NULL,
    alimento_id INT NOT NULL,
    per_capita DECIMAL(10,3) NOT NULL CHECK (per_capita > 0),
    total DECIMAL(20,3) NOT NULL CHECK (total > 0),
    UNIQUE (pedido_id, alimento_id),
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id),
    FOREIGN KEY (alimento_id) REFERENCES alimentos(id)
) ENGINE=InnoDB;
