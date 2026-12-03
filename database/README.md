# Banco de dados

Flyway aplica `backend/src/main/resources/db/migration/V1__criar_estrutura.sql` na primeira inicialização. O esquema mantém as colunas do SQLite legado: `id`, `nome`, `tipo`, `entrada`, `saida`, `destino`, `pessoa_visitada`, `motivo`, `observacoes`; também mantém `configuracoes`.

O legado usa tipos com acentos e maiúsculas. O importador converte para enum uppercase sem acento, usado pela API Java.
