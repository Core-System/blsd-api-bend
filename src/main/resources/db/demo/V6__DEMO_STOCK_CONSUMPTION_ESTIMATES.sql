-- Provisional demo estimates; update them to match the clinic's actual protocols.
UPDATE servico_produto sp
JOIN produto p ON p.id = sp.produto_id
SET sp.quantidade_por_servico = CASE p.nome
    WHEN 'Gel de limpeza facial' THEN 0.010
    WHEN 'Máscara calmante' THEN 0.020
    WHEN 'Solução para peeling' THEN 0.010
    WHEN 'Óleo para massagem' THEN 0.030
    WHEN 'Sérum hidratante' THEN 0.010
    WHEN 'Gel condutor para laser' THEN 0.020
    WHEN 'Luvas descartáveis' THEN 1.000
    WHEN 'Gaze esterilizada' THEN 2.000
    ELSE NULL
END
WHERE sp.quantidade_por_servico IS NULL;
