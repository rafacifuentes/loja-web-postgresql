-- Banco da atividade: PostgreSQL 14+.
-- O Docker Compose cria loja_web e executa este script na primeira inicialização do volume.

CREATE TABLE IF NOT EXISTS usuario (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS produto (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    descricao VARCHAR(500) NOT NULL,
    preco NUMERIC(10, 2) NOT NULL CHECK (preco >= 0),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    icone VARCHAR(20) NOT NULL DEFAULT '🛍️'
);

CREATE TABLE IF NOT EXISTS pedido (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuario(id),
    data_hora TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total NUMERIC(12, 2) NOT NULL CHECK (total >= 0)
);

CREATE TABLE IF NOT EXISTS pedido_item (
    id BIGSERIAL PRIMARY KEY,
    pedido_id BIGINT NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
    produto_id BIGINT NOT NULL REFERENCES produto(id),
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(10, 2) NOT NULL CHECK (preco_unitario >= 0)
);

CREATE INDEX IF NOT EXISTS idx_pedido_usuario ON pedido(usuario_id);
CREATE INDEX IF NOT EXISTS idx_pedido_item_pedido ON pedido_item(pedido_id);

-- Contas didáticas: carlos@loja.com / 123456 e ana@loja.com / 123456.
-- Para a atividade, a senha fica em texto simples. Em produção, deve-se usar hash forte.
INSERT INTO usuario (nome, email, senha, ativo) VALUES
    ('Carlos Lima', 'carlos@loja.com', '123456', TRUE),
    ('Ana Beatriz Santos', 'ana@loja.com', '123456', TRUE)
ON CONFLICT (email) DO NOTHING;

INSERT INTO produto (nome, descricao, preco, ativo, icone)
SELECT dados.nome, dados.descricao, dados.preco, TRUE, dados.icone
FROM (VALUES
    ('Notebook', 'Notebook para trabalho e estudos.', 3500.00::NUMERIC, '💻'),
    ('Mouse', 'Mouse óptico USB.', 80.00::NUMERIC, '🖱️'),
    ('Teclado Mecânico', 'Teclado mecânico para produtividade.', 250.00::NUMERIC, '⌨️'),
    ('Monitor', 'Monitor para estação de trabalho.', 1200.00::NUMERIC, '🖥️'),
    ('Headset', 'Headset para aulas e reuniões.', 180.00::NUMERIC, '🎧')
) AS dados(nome, descricao, preco, icone)
WHERE NOT EXISTS (SELECT 1 FROM produto p WHERE p.nome = dados.nome);
