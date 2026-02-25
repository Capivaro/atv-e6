
DROP DATABASE IF EXISTS prato_na_tela;

CREATE DATABASE prato_na_tela;
USE prato_na_tela;

CREATE TABLE gostos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    especificacoes TEXT,
    nota DECIMAL(3,1),
    ativo BOOLEAN DEFAULT TRUE,
    UNIQUE KEY unique_nome_gosto (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tipos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    nota DECIMAL(3,1),
    ativo BOOLEAN DEFAULT TRUE,
    UNIQUE KEY unique_nome_tipo (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- TABELA: ingredientes
-- =====================================================
CREATE TABLE ingredientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    gosto_id INT,
    desconto DECIMAL(5,2) DEFAULT 0,
    descricao TEXT,
    preco_medio DECIMAL(10,2) DEFAULT 0,
    nota DECIMAL(3,1),
    ativo BOOLEAN DEFAULT TRUE,
    UNIQUE KEY unique_nome_ingrediente (nome),
    FOREIGN KEY (gosto_id) REFERENCES gostos(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE receitas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tipo_id INT,
    gosto_id INT,
    descricao TEXT,
    preco_medio DECIMAL(10,2) DEFAULT 0,
    nota DECIMAL(3,1),
    ativo BOOLEAN DEFAULT TRUE,
    UNIQUE KEY unique_nome_receita (nome),
    FOREIGN KEY (tipo_id) REFERENCES tipos(id) ON DELETE SET NULL,
    FOREIGN KEY (gosto_id) REFERENCES gostos(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE receita_ingredientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    receita_id INT NOT NULL,
    ingrediente_id INT NOT NULL,
    quantidade VARCHAR(50) NOT NULL,
    observacoes TEXT,
    UNIQUE KEY unique_receita_ingrediente (receita_id, ingrediente_id),
    FOREIGN KEY (receita_id) REFERENCES receitas(id) ON DELETE CASCADE,
    FOREIGN KEY (ingrediente_id) REFERENCES ingredientes(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_gostos_ativo ON gostos(ativo);
CREATE INDEX idx_tipos_ativo ON tipos(ativo);
CREATE INDEX idx_ingredientes_ativo ON ingredientes(ativo);
CREATE INDEX idx_ingredientes_gosto ON ingredientes(gosto_id);
CREATE INDEX idx_receitas_ativo ON receitas(ativo);
CREATE INDEX idx_receitas_tipo ON receitas(tipo_id);
CREATE INDEX idx_receitas_gosto ON receitas(gosto_id);
CREATE INDEX idx_receitas_preco ON receitas(preco_medio);
CREATE INDEX idx_receitas_nota ON receitas(nota);

INSERT INTO gostos (nome, especificacoes, nota) VALUES
('Doce', 'Sabores doces em geral', 4.5),
('Salgado', 'Sabores salgados', 4.0),
('Azedo', 'Sabores cítricos e azedos', 3.5),
('Amargo', 'Sabores amargos', 3.0),
('Umami', 'Sabor umami', 4.8);

INSERT INTO tipos (nome, descricao, nota) VALUES
('Sobremesa', 'Pratos doces servidos após a refeição', 4.8),
('Prato Principal', 'Pratos principais da refeição', 4.5),
('Entrada', 'Pratos servidos antes do prato principal', 4.2),
('Acompanhamento', 'Pratos que acompanham o principal', 4.0),
('Bebida', 'Bebidas em geral', 4.3);

-- Inserir ingredientes exemplo
INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) 
SELECT 'Açúcar', id, 0, 'Açúcar refinado', 5.99, 4.5 FROM gostos WHERE nome = 'Doce';

INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) 
SELECT 'Sal', id, 0, 'Sal refinado', 2.50, 4.0 FROM gostos WHERE nome = 'Salgado';

INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) 
SELECT 'Limão', id, 0, 'Limão tahiti', 3.99, 4.2 FROM gostos WHERE nome = 'Azedo';

INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) 
SELECT 'Café', id, 0, 'Café em pó', 12.90, 4.7 FROM gostos WHERE nome = 'Amargo';

INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) 
SELECT 'Molho de Soja', id, 0, 'Shoyu', 8.50, 4.3 FROM gostos WHERE nome = 'Umami';

INSERT INTO receitas (nome, tipo_id, gosto_id, descricao, preco_medio, nota)
SELECT 'Pudim de Leite', t.id, g.id, 'Pudim de leite condensado com calda de caramelo', 25.90, 5.0
FROM tipos t, gostos g WHERE t.nome = 'Sobremesa' AND g.nome = 'Doce';

INSERT INTO receitas (nome, tipo_id, gosto_id, descricao, preco_medio, nota)
SELECT 'Feijoada', t.id, g.id, 'Feijoada completa com carnes', 45.90, 4.8
FROM tipos t, gostos g WHERE t.nome = 'Prato Principal' AND g.nome = 'Salgado';

INSERT INTO receita_ingredientes (receita_id, ingrediente_id, quantidade, observacoes)
SELECT r.id, i.id, '1 lata', 'Leite condensado'
FROM receitas r, ingredientes i WHERE r.nome = 'Pudim de Leite' AND i.nome = 'Açúcar';

CREATE VIEW vw_receitas_completas AS
SELECT 
    r.id,
    r.nome AS receita_nome,
    t.nome AS tipo_nome,
    g.nome AS gosto_nome,
    r.descricao,
    r.preco_medio,
    r.nota,
    r.ativo
FROM receitas r
LEFT JOIN tipos t ON r.tipo_id = t.id
LEFT JOIN gostos g ON r.gosto_id = g.id;

CREATE VIEW vw_ingredientes_receita AS
SELECT 
    r.id AS receita_id,
    r.nome AS receita_nome,
    i.nome AS ingrediente_nome,
    ri.quantidade,
    ri.observacoes
FROM receita_ingredientes ri
JOIN receitas r ON ri.receita_id = r.id
JOIN ingredientes i ON ri.ingrediente_id = i.id
WHERE r.ativo = TRUE AND i.ativo = TRUE;

DELIMITER $$

-- Procedure para buscar receitas por filtros
CREATE PROCEDURE sp_buscar_receitas(
    IN p_tipo VARCHAR(100),
    IN p_gosto VARCHAR(100),
    IN p_nota_min DECIMAL(3,1),
    IN p_preco_max DECIMAL(10,2)
)
BEGIN
    SELECT r.*, t.nome as tipo_nome, g.nome as gosto_nome
    FROM receitas r
    LEFT JOIN tipos t ON r.tipo_id = t.id
    LEFT JOIN gostos g ON r.gosto_id = g.id
    WHERE r.ativo = TRUE
        AND (p_tipo IS NULL OR t.nome = p_tipo)
        AND (p_gosto IS NULL OR g.nome = p_gosto)
        AND (p_nota_min IS NULL OR r.nota >= p_nota_min)
        AND (p_preco_max IS NULL OR r.preco_medio <= p_preco_max)
    ORDER BY r.nome;
END$$

CREATE PROCEDURE sp_excluir_gosto(IN p_nome_gosto VARCHAR(100))
BEGIN
    DECLARE gosto_id INT;
    
    SELECT id INTO gosto_id FROM gostos WHERE nome = p_nome_gosto;
    
    IF EXISTS (SELECT 1 FROM ingredientes WHERE gosto_id = gosto_id AND ativo = TRUE) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Gosto está em uso por ingredientes';
    ELSE
        UPDATE gostos SET ativo = FALSE WHERE id = gosto_id;
    END IF;
END$$

DELIMITER ;



SELECT 'Banco de dados criado com sucesso!' AS Mensagem;
SELECT COUNT(*) AS Total_Tabelas 
FROM information_schema.tables 
WHERE table_schema = 'prato_na_tela';