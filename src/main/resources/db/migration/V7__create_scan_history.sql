CREATE TABLE tb_scan_history (
    id UUID PRIMARY KEY,
    scan_date DATE NOT NULL,
    camera VARCHAR(10) NOT NULL CHECK (camera IN ('Interna', 'USB')),
    duration VARCHAR(30),
    frames INTEGER CHECK (frames BETWEEN 0 AND 1000000),
    alerts INTEGER CHECK (alerts BETWEEN 0 AND 1000000),
    summary VARCHAR(240) NOT NULL,
    source VARCHAR(80) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO tb_scan_history (id, scan_date, camera, duration, frames, alerts, summary, source) VALUES
    ('26967437-cf3b-421f-8bcb-5bb97f593801', '2026-11-23', 'USB', '33 min 45 s', 18834, 5,
     'Sessão de 23 para 24/11. p95 de processamento de 201,33 ms nos últimos 512 ciclos.', 'Diagnóstico local · Apêndice D'),
    ('26967437-cf3b-421f-8bcb-5bb97f593802', '2026-11-05', 'USB', 'Cerca de 20 min', NULL, NULL,
     'Observação do funcionamento em sala de aula. O TCC inclui fotos do ambiente.', 'Observação em sala · TCC §8.4'),
    ('26967437-cf3b-421f-8bcb-5bb97f593803', '2026-09-16', 'Interna', NULL, NULL, NULL,
     'p95 de 685,66 ms da captura até o retorno de início da síntese, em quatro pares válidos.', 'Piloto de latência · TCC §8.3'),
    ('26967437-cf3b-421f-8bcb-5bb97f593804', '2026-08-21', 'Interna', NULL, NULL, NULL,
     'Tempo médio de processamento de 94,51 ms por ciclo, em 300 ciclos.', 'Benchmark · TCC §8.3');
