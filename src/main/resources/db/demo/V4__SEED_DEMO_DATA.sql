-- Loaded only by the demo Spring profile. Demo accounts use the password: password.

DROP TEMPORARY TABLE IF EXISTS demo_seed_numbers;
CREATE TEMPORARY TABLE demo_seed_numbers (
    n INT NOT NULL PRIMARY KEY
);

INSERT INTO demo_seed_numbers (n) VALUES
(1), (2), (3), (4), (5), (6), (7), (8), (9), (10),
(11), (12), (13), (14), (15), (16), (17), (18), (19), (20),
(21), (22), (23), (24), (25), (26), (27), (28), (29), (30),
(31), (32), (33), (34), (35), (36), (37), (38), (39), (40),
(41), (42), (43), (44), (45), (46), (47), (48);

SET @demo_password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxadL17lhWy';

INSERT INTO endereco (cep, logradouro, bairro, cidade, uf, numero, complemento)
SELECT '00000-007', 'Rua dos Dados de Demonstração', 'Jardim Blessed', 'São Paulo', 'SP', '7007', 'Unidade demonstrativa'
WHERE NOT EXISTS (
    SELECT 1
    FROM endereco
    WHERE logradouro = 'Rua dos Dados de Demonstração'
      AND numero = '7007'
      AND cidade = 'São Paulo'
);

INSERT INTO empresa (nome_fantasia, cnpj, email, telefone, endereco_id)
SELECT
    'Blessed7 - Demonstração',
    '00.000.007/0001-00',
    'contato@blessed7.com',
    '11900000007',
    e.id
FROM endereco e
WHERE e.logradouro = 'Rua dos Dados de Demonstração'
  AND e.numero = '7007'
  AND e.cidade = 'São Paulo'
  AND NOT EXISTS (
      SELECT 1 FROM empresa WHERE nome_fantasia = 'Blessed7 - Demonstração'
  )
ORDER BY e.id
LIMIT 1;

INSERT INTO produto (nome, preco, quantidade)
SELECT demo.nome, demo.preco, demo.quantidade
FROM (
    SELECT 'Gel de limpeza facial' AS nome, 45.90 AS preco, 18 AS quantidade
    UNION ALL SELECT 'Máscara calmante', 79.90, 12
    UNION ALL SELECT 'Solução para peeling', 129.90, 8
    UNION ALL SELECT 'Óleo para massagem', 69.90, 15
    UNION ALL SELECT 'Sérum hidratante', 89.90, 11
    UNION ALL SELECT 'Gel condutor para laser', 49.90, 10
    UNION ALL SELECT 'Luvas descartáveis', 19.90, 40
    UNION ALL SELECT 'Gaze esterilizada', 14.90, 30
) demo
WHERE NOT EXISTS (
    SELECT 1 FROM produto p WHERE p.nome = demo.nome
);

INSERT INTO movimentacao (produto_id, tipo, quantidade, data_hora, observacao)
SELECT p.id, 'ENTRADA', p.quantidade, NOW(), 'Carga inicial de demonstração'
FROM produto p
WHERE p.nome IN (
    'Gel de limpeza facial',
    'Máscara calmante',
    'Solução para peeling',
    'Óleo para massagem',
    'Sérum hidratante',
    'Gel condutor para laser',
    'Luvas descartáveis',
    'Gaze esterilizada'
)
AND NOT EXISTS (
    SELECT 1
    FROM movimentacao m
    WHERE m.produto_id = p.id
      AND m.observacao = 'Carga inicial de demonstração'
);

INSERT INTO servico_produto (servico_id, produto_id)
SELECT s.id, p.id
FROM (
    SELECT 'Limpeza de Pele' AS servico, 'Gel de limpeza facial' AS produto
    UNION ALL SELECT 'Limpeza de Pele', 'Máscara calmante'
    UNION ALL SELECT 'Limpeza de Pele', 'Luvas descartáveis'
    UNION ALL SELECT 'Peeling de Diamante', 'Solução para peeling'
    UNION ALL SELECT 'Peeling de Diamante', 'Luvas descartáveis'
    UNION ALL SELECT 'Massagem Relaxante', 'Óleo para massagem'
    UNION ALL SELECT 'Massagem Relaxante', 'Luvas descartáveis'
    UNION ALL SELECT 'Skinbooster', 'Sérum hidratante'
    UNION ALL SELECT 'Skinbooster', 'Gaze esterilizada'
    UNION ALL SELECT 'Drenagem Linfática', 'Óleo para massagem'
    UNION ALL SELECT 'Drenagem Linfática', 'Luvas descartáveis'
    UNION ALL SELECT 'Depilação (Cera e Laser)', 'Gel condutor para laser'
    UNION ALL SELECT 'Depilação (Cera e Laser)', 'Luvas descartáveis'
) demo
JOIN servico s ON s.nome = demo.servico
JOIN produto p ON p.nome = demo.produto
WHERE NOT EXISTS (
    SELECT 1
    FROM servico_produto sp
    WHERE sp.servico_id = s.id
      AND sp.produto_id = p.id
);

INSERT INTO cliente (
    nome, email, senha, url_foto, data_criacao, data_nasc, telefone, acesso_id
)
SELECT
    demo.nome,
    demo.email,
    @demo_password_hash,
    NULL,
    DATE_SUB(NOW(), INTERVAL demo.n DAY),
    demo.data_nasc,
    NULL,
    a.id
FROM (
    SELECT 1 AS n, 'Ana Clara Martins' AS nome, 'ana.clara.martins@blessed7.com' AS email, '1994-04-12' AS data_nasc, NULL AS telefone
    UNION ALL SELECT 2, 'Beatriz Oliveira', 'beatriz.oliveira@blessed7.com', '1989-08-23', NULL
    UNION ALL SELECT 3, 'Camila Souza', 'camila.souza@blessed7.com', '1997-01-05', NULL
    UNION ALL SELECT 4, 'Daniela Ferreira', 'daniela.ferreira@blessed7.com', '1992-11-18', NULL
    UNION ALL SELECT 5, 'Eduarda Costa', 'eduarda.costa@blessed7.com', '1987-06-30', NULL
    UNION ALL SELECT 6, 'Fernanda Lima', 'fernanda.lima@blessed7.com', '1995-03-09', NULL
    UNION ALL SELECT 7, 'Gabriela Almeida', 'gabriela.almeida@blessed7.com', '1990-12-14', NULL
    UNION ALL SELECT 8, 'Helena Ribeiro', 'helena.ribeiro@blessed7.com', '1998-07-21', NULL
    UNION ALL SELECT 9, 'Isabela Carvalho', 'isabela.carvalho@blessed7.com', '1986-02-26', NULL
    UNION ALL SELECT 10, 'Juliana Gomes', 'juliana.gomes@blessed7.com', '1993-10-03', NULL
    UNION ALL SELECT 11, 'Larissa Barbosa', 'larissa.barbosa@blessed7.com', '1996-05-16', NULL
    UNION ALL SELECT 12, 'Mariana Rodrigues', 'mariana.rodrigues@blessed7.com', '1988-09-27', NULL
) demo
JOIN acesso a ON a.nome = 'CLIENTE'
WHERE NOT EXISTS (
    SELECT 1 FROM cliente c WHERE c.email = demo.email
);

INSERT INTO endereco (cep, logradouro, bairro, cidade, uf, numero, complemento)
SELECT dados.cep, dados.logradouro, dados.bairro, 'São Paulo', 'SP', dados.numero, NULL
FROM (
    SELECT '05435-000' AS cep, 'Rua Harmonia' AS logradouro, 'Vila Madalena' AS bairro, '342' AS numero
    UNION ALL SELECT '05422-001', 'Rua dos Pinheiros', 'Pinheiros', '880'
    UNION ALL SELECT '01310-100', 'Avenida Paulista', 'Bela Vista', '1000'
    UNION ALL SELECT '01426-001', 'Rua Oscar Freire', 'Cerqueira César', '450'
    UNION ALL SELECT '04029-200', 'Avenida Ibirapuera', 'Moema', '2100'
    UNION ALL SELECT '03307-000', 'Rua Tuiuti', 'Tatuapé', '1023'
    UNION ALL SELECT '04101-000', 'Rua Vergueiro', 'Vila Mariana', '1500'
    UNION ALL SELECT '05042-000', 'Rua Clélia', 'Lapa', '700'
    UNION ALL SELECT '02511-000', 'Avenida Braz Leme', 'Casa Verde', '1300'
    UNION ALL SELECT '04534-002', 'Rua Joaquim Floriano', 'Itaim Bibi', '500'
    UNION ALL SELECT '04551-060', 'Rua Funchal', 'Vila Olímpia', '250'
    UNION ALL SELECT '01411-000', 'Rua Padre João Manuel', 'Jardins', '100'
) dados
WHERE NOT EXISTS (
    SELECT 1
    FROM endereco e
    WHERE e.logradouro = dados.logradouro
      AND e.numero = dados.numero
      AND e.bairro = dados.bairro
      AND e.cidade = 'São Paulo'
);

UPDATE cliente c
JOIN (
    SELECT 'ana.clara.martins@blessed7.com' AS email, 'Rua Harmonia' AS logradouro, 'Vila Madalena' AS bairro, '342' AS numero
    UNION ALL SELECT 'beatriz.oliveira@blessed7.com', 'Rua dos Pinheiros', 'Pinheiros', '880'
    UNION ALL SELECT 'camila.souza@blessed7.com', 'Avenida Paulista', 'Bela Vista', '1000'
    UNION ALL SELECT 'daniela.ferreira@blessed7.com', 'Rua Oscar Freire', 'Cerqueira César', '450'
    UNION ALL SELECT 'eduarda.costa@blessed7.com', 'Avenida Ibirapuera', 'Moema', '2100'
    UNION ALL SELECT 'fernanda.lima@blessed7.com', 'Rua Tuiuti', 'Tatuapé', '1023'
    UNION ALL SELECT 'gabriela.almeida@blessed7.com', 'Rua Vergueiro', 'Vila Mariana', '1500'
    UNION ALL SELECT 'helena.ribeiro@blessed7.com', 'Rua Clélia', 'Lapa', '700'
    UNION ALL SELECT 'isabela.carvalho@blessed7.com', 'Avenida Braz Leme', 'Casa Verde', '1300'
    UNION ALL SELECT 'juliana.gomes@blessed7.com', 'Rua Joaquim Floriano', 'Itaim Bibi', '500'
    UNION ALL SELECT 'larissa.barbosa@blessed7.com', 'Rua Funchal', 'Vila Olímpia', '250'
    UNION ALL SELECT 'mariana.rodrigues@blessed7.com', 'Rua Padre João Manuel', 'Jardins', '100'
) dados ON dados.email = c.email
JOIN endereco e
    ON e.logradouro = dados.logradouro
   AND e.bairro = dados.bairro
   AND e.numero = dados.numero
   AND e.cidade = 'São Paulo'
SET c.endereco_id = e.id;

INSERT INTO funcionario (
    nome, email, senha, url_foto, data_criacao, cpf, empresa_id, acesso_id
)
SELECT
    demo.nome,
    demo.email,
    @demo_password_hash,
    NULL,
    DATE_SUB(NOW(), INTERVAL demo.n DAY),
    demo.cpf,
    empresa.id,
    acesso.id
FROM (
    SELECT 1 AS n, 'Marina Duarte' AS nome, 'marina.duarte@blessed7.com' AS email, '24759316809' AS cpf, 'GESTOR' AS perfil
    UNION ALL SELECT 2, 'Paula Nascimento', 'paula.nascimento@blessed7.com', '38571620407', 'FUNCIONARIO'
    UNION ALL SELECT 3, 'Renata Campos', 'renata.campos@blessed7.com', '69824157328', 'FUNCIONARIO'
    UNION ALL SELECT 4, 'Sofia Mendes', 'sofia.mendes@blessed7.com', '50287341941', 'FUNCIONARIO'
) demo
JOIN acesso ON acesso.nome = demo.perfil
JOIN empresa ON empresa.nome_fantasia = 'Blessed7 - Demonstração'
WHERE NOT EXISTS (
    SELECT 1 FROM funcionario f WHERE f.email = demo.email
)
ORDER BY empresa.id
LIMIT 4;

INSERT INTO consulta (
    data_hora_inicio, data_hora_fim, tipo_pagamento, data_pagamento,
    local_consulta, cal_booking_uid, status_consulta, fk_cliente, fk_funcionario
)
SELECT
    TIMESTAMP(
        DATE_SUB(CURRENT_DATE, INTERVAL (MOD(n.n * 17, 90) + 1) DAY),
        MAKETIME(9 + MOD(n.n, 8), MOD(n.n, 2) * 30, 0)
    ),
    DATE_ADD(
        TIMESTAMP(
            DATE_SUB(CURRENT_DATE, INTERVAL (MOD(n.n * 17, 90) + 1) DAY),
            MAKETIME(9 + MOD(n.n, 8), MOD(n.n, 2) * 30, 0)
        ),
        INTERVAL 60 MINUTE
    ),
    CASE MOD(n.n, 4)
        WHEN 0 THEN 'PIX'
        WHEN 1 THEN 'CREDITO'
        WHEN 2 THEN 'DEBITO'
        ELSE 'DINHEIRO'
    END,
    DATE_SUB(CURRENT_DATE, INTERVAL (MOD(n.n * 17, 90) + 1) DAY),
    'CLINICA',
    CONCAT('DEMO-H-', LPAD(n.n, 3, '0')),
    'CONCLUIDA',
    c.id,
    f.id
FROM demo_seed_numbers n
JOIN cliente c
    ON c.email = CASE MOD(n.n - 1, 12)
        WHEN 0 THEN 'ana.clara.martins@blessed7.com'
        WHEN 1 THEN 'beatriz.oliveira@blessed7.com'
        WHEN 2 THEN 'camila.souza@blessed7.com'
        WHEN 3 THEN 'daniela.ferreira@blessed7.com'
        WHEN 4 THEN 'eduarda.costa@blessed7.com'
        WHEN 5 THEN 'fernanda.lima@blessed7.com'
        WHEN 6 THEN 'gabriela.almeida@blessed7.com'
        WHEN 7 THEN 'helena.ribeiro@blessed7.com'
        WHEN 8 THEN 'isabela.carvalho@blessed7.com'
        WHEN 9 THEN 'juliana.gomes@blessed7.com'
        WHEN 10 THEN 'larissa.barbosa@blessed7.com'
        ELSE 'mariana.rodrigues@blessed7.com'
    END
JOIN funcionario f
    ON f.email = CASE MOD(n.n - 1, 3)
        WHEN 0 THEN 'paula.nascimento@blessed7.com'
        WHEN 1 THEN 'renata.campos@blessed7.com'
        ELSE 'sofia.mendes@blessed7.com'
    END
JOIN servico s
    ON s.nome = CASE MOD(n.n - 1, 6)
        WHEN 0 THEN 'Limpeza de Pele'
        WHEN 1 THEN 'Massagem Relaxante'
        WHEN 2 THEN 'Peeling de Diamante'
        WHEN 3 THEN 'Skinbooster'
        WHEN 4 THEN 'Drenagem Linfática'
        ELSE 'Depilação (Cera e Laser)'
    END
WHERE NOT EXISTS (
    SELECT 1 FROM consulta existing
    WHERE existing.cal_booking_uid = CONCAT('DEMO-H-', LPAD(n.n, 3, '0'))
);

INSERT INTO consulta_servico (consulta_id, servico_id)
SELECT c.id, s.id
FROM consulta c
JOIN demo_seed_numbers n
    ON c.cal_booking_uid = CONCAT('DEMO-H-', LPAD(n.n, 3, '0'))
JOIN servico s
    ON s.nome = CASE MOD(n.n - 1, 6)
        WHEN 0 THEN 'Limpeza de Pele'
        WHEN 1 THEN 'Massagem Relaxante'
        WHEN 2 THEN 'Peeling de Diamante'
        WHEN 3 THEN 'Skinbooster'
        WHEN 4 THEN 'Drenagem Linfática'
        ELSE 'Depilação (Cera e Laser)'
    END
WHERE NOT EXISTS (
    SELECT 1 FROM consulta_servico cs
    WHERE cs.consulta_id = c.id AND cs.servico_id = s.id
);

INSERT INTO avaliacao (nota, descricao, cliente_id)
SELECT
    5,
    CONCAT('Avaliação de demonstração #', LPAD(n.n, 3, '0')),
    c.fk_cliente
FROM demo_seed_numbers n
JOIN consulta c ON c.cal_booking_uid = CONCAT('DEMO-H-', LPAD(n.n, 3, '0'))
WHERE MOD(n.n, 3) = 0
  AND c.status_consulta = 'CONCLUIDA'
  AND NOT EXISTS (
      SELECT 1
      FROM avaliacao a
      WHERE a.descricao = CONCAT('Avaliação de demonstração #', LPAD(n.n, 3, '0'))
  );

UPDATE consulta c
JOIN demo_seed_numbers n
    ON c.cal_booking_uid = CONCAT('DEMO-H-', LPAD(n.n, 3, '0'))
JOIN avaliacao a
    ON a.cliente_id = c.fk_cliente
   AND a.descricao = CONCAT('Avaliação de demonstração #', LPAD(n.n, 3, '0'))
SET c.avaliacao_id = a.id
WHERE MOD(n.n, 3) = 0
  AND c.avaliacao_id IS NULL;

UPDATE avaliacao a
JOIN consulta c ON c.avaliacao_id = a.id
SET a.descricao = CASE CAST(RIGHT(c.cal_booking_uid, 3) AS UNSIGNED)
    WHEN 3 THEN 'A limpeza foi feita com muito cuidado e a profissional explicou cada etapa. Minha pele ficou macia e o atendimento foi ótimo.'
    WHEN 6 THEN 'Fui para uma massagem depois de uma semana corrida e saí bem mais leve. O ambiente é tranquilo e a equipe muito atenciosa.'
    WHEN 9 THEN 'Gostei do peeling, recebi orientações claras antes e depois do procedimento e me senti segura durante todo o atendimento.'
    WHEN 12 THEN 'O resultado do skinbooster ficou natural, exatamente o que eu queria. A profissional tirou minhas dúvidas com paciência.'
    WHEN 15 THEN 'A drenagem foi muito relaxante e a profissional teve bastante cuidado. Já estou pensando em marcar a próxima sessão.'
    WHEN 18 THEN 'Atendimento pontual e cuidadoso. Explicaram as opções de depilação e respeitaram meu conforto durante o procedimento.'
    WHEN 21 THEN 'Minha limpeza de pele foi ótima: atendimento delicado, ambiente agradável e boas orientações para cuidar da pele em casa.'
    WHEN 24 THEN 'A massagem foi exatamente o que eu precisava para relaxar. Saí descansada e gostei muito da atenção da equipe.'
    WHEN 27 THEN 'Fiz o peeling com um pouco de receio, mas me explicaram tudo com calma. A experiência foi tranquila e o cuidado no pós fez diferença.'
    WHEN 30 THEN 'Gostei do resultado do skinbooster, ficou discreto e natural. Fui bem atendida desde a avaliação até o final.'
    WHEN 33 THEN 'A sessão de drenagem foi muito bem conduzida e me senti confortável o tempo todo. O espaço também é muito acolhedor.'
    WHEN 36 THEN 'A profissional foi cuidadosa e explicou cada etapa da depilação. Foi uma experiência bem mais tranquila do que eu esperava.'
    WHEN 39 THEN 'Voltei para fazer limpeza de pele e, mais uma vez, fui muito bem atendida. Minha pele ficou com uma sensação ótima.'
    WHEN 42 THEN 'Ambiente calmo, atendimento atencioso e uma massagem muito relaxante. Foi um ótimo momento para cuidar de mim.'
    WHEN 45 THEN 'O peeling foi feito com bastante atenção e recebi orientações claras para os dias seguintes. Gostei muito do resultado.'
    WHEN 48 THEN 'Profissional atenciosa e resultado natural. A consulta foi tranquila e todas as minhas dúvidas foram respondidas.'
    ELSE a.descricao
END
WHERE c.cal_booking_uid REGEXP '^DEMO-H-[0-9]{3}$'
  AND a.descricao LIKE 'Avaliação de demonstração #%';

UPDATE avaliacao a
JOIN consulta c ON c.avaliacao_id = a.id
SET a.nota = 5
WHERE c.cal_booking_uid REGEXP '^DEMO-H-[0-9]{3}$';

INSERT INTO consulta (
    data_hora_inicio, data_hora_fim, tipo_pagamento, data_pagamento,
    local_consulta, cal_booking_uid, status_consulta, fk_cliente, fk_funcionario
)
SELECT
    TIMESTAMP(DATE_ADD(CURRENT_DATE, INTERVAL future.n DAY), MAKETIME(10 + future.n, 0, 0)),
    DATE_ADD(
        TIMESTAMP(DATE_ADD(CURRENT_DATE, INTERVAL future.n DAY), MAKETIME(10 + future.n, 0, 0)),
        INTERVAL 60 MINUTE
    ),
    NULL,
    NULL,
    'CLINICA',
    NULL,
    'PENDENTE',
    c.id,
    f.id
FROM (
    SELECT 1 AS n
    UNION ALL SELECT 2
    UNION ALL SELECT 3
    UNION ALL SELECT 4
    UNION ALL SELECT 5
) future
JOIN cliente c
    ON c.email = CASE future.n
        WHEN 1 THEN 'ana.clara.martins@blessed7.com'
        WHEN 2 THEN 'beatriz.oliveira@blessed7.com'
        WHEN 3 THEN 'camila.souza@blessed7.com'
        WHEN 4 THEN 'daniela.ferreira@blessed7.com'
        ELSE 'eduarda.costa@blessed7.com'
    END
JOIN funcionario f
    ON f.email = CASE MOD(future.n - 1, 3)
        WHEN 0 THEN 'paula.nascimento@blessed7.com'
        WHEN 1 THEN 'renata.campos@blessed7.com'
        ELSE 'sofia.mendes@blessed7.com'
    END
JOIN servico s
    ON s.nome = CASE MOD(future.n - 1, 6)
        WHEN 0 THEN 'Limpeza de Pele'
        WHEN 1 THEN 'Massagem Relaxante'
        WHEN 2 THEN 'Peeling de Diamante'
        WHEN 3 THEN 'Skinbooster'
        WHEN 4 THEN 'Drenagem Linfática'
        ELSE 'Depilação (Cera e Laser)'
    END
WHERE NOT EXISTS (
    SELECT 1 FROM consulta existing
    WHERE existing.fk_cliente = c.id
      AND existing.data_hora_inicio = TIMESTAMP(
          DATE_ADD(CURRENT_DATE, INTERVAL future.n DAY),
          MAKETIME(10 + future.n, 0, 0)
      )
);

INSERT INTO consulta_servico (consulta_id, servico_id)
SELECT c.id, s.id
FROM consulta c
JOIN (
    SELECT 1 AS n
    UNION ALL SELECT 2
    UNION ALL SELECT 3
    UNION ALL SELECT 4
    UNION ALL SELECT 5
) future
    ON c.data_hora_inicio = TIMESTAMP(
        DATE_ADD(CURRENT_DATE, INTERVAL future.n DAY),
        MAKETIME(10 + future.n, 0, 0)
    )
JOIN cliente cl
    ON cl.id = c.fk_cliente
   AND cl.email = CASE future.n
        WHEN 1 THEN 'ana.clara.martins@blessed7.com'
        WHEN 2 THEN 'beatriz.oliveira@blessed7.com'
        WHEN 3 THEN 'camila.souza@blessed7.com'
        WHEN 4 THEN 'daniela.ferreira@blessed7.com'
        ELSE 'eduarda.costa@blessed7.com'
    END
JOIN servico s
    ON s.nome = CASE future.n
        WHEN 1 THEN 'Limpeza de Pele'
        WHEN 2 THEN 'Massagem Relaxante'
        WHEN 3 THEN 'Peeling de Diamante'
        WHEN 4 THEN 'Skinbooster'
        WHEN 5 THEN 'Drenagem Linfática'
    END
WHERE c.status_consulta = 'PENDENTE'
  AND NOT EXISTS (
      SELECT 1 FROM consulta_servico cs
      WHERE cs.consulta_id = c.id AND cs.servico_id = s.id
  );

DROP TEMPORARY TABLE IF EXISTS demo_seed_numbers;
