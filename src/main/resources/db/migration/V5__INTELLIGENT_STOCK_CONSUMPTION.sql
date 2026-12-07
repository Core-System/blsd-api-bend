UPDATE produto
SET quantidade = 0
WHERE quantidade IS NULL;

ALTER TABLE produto
    MODIFY quantidade DECIMAL(12, 3) NOT NULL,
    ADD COLUMN unidade_medida VARCHAR(20) NOT NULL DEFAULT 'UN';

UPDATE produto
SET unidade_medida = 'FRASCO'
WHERE nome IN (
    'Gel de limpeza facial',
    'Máscara calmante',
    'Solução para peeling',
    'Óleo para massagem',
    'Sérum hidratante',
    'Gel condutor para laser'
);

UPDATE produto
SET unidade_medida = 'PAR'
WHERE nome = 'Luvas descartáveis';

ALTER TABLE movimentacao
    MODIFY quantidade DECIMAL(12, 3) NOT NULL,
    ADD COLUMN consulta_id BIGINT NULL,
    ADD CONSTRAINT fk_movimentacao_consulta
        FOREIGN KEY (consulta_id) REFERENCES consulta (id),
    ADD CONSTRAINT uk_movimentacao_consulta_produto
        UNIQUE (consulta_id, produto_id);

ALTER TABLE servico_produto
    DROP PRIMARY KEY,
    ADD COLUMN id BIGINT NOT NULL AUTO_INCREMENT FIRST,
    ADD COLUMN quantidade_por_servico DECIMAL(12, 3) NULL,
    ADD PRIMARY KEY (id),
    ADD CONSTRAINT uk_servico_produto UNIQUE (servico_id, produto_id);
