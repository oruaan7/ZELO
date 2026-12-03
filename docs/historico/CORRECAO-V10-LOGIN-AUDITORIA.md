# Correção V10 — Login e Auditoria

## Login
- A tela de login agora força a atualização da detecção de mudanças ao iniciar e finalizar a autenticação.
- Em falhas de autenticação, a mensagem e a liberação do botão são aplicadas dentro de `NgZone.run`, com `ChangeDetectorRef.detectChanges()`.
- O bloco `finally` mantém o botão liberado tanto em sucesso quanto em falha.

## Auditoria
- A tela atualiza explicitamente o estado após a resposta HTTP, tanto em sucesso quanto em erro.
- A mensagem de erro inclui o status HTTP quando o backend não retorna uma mensagem estruturada.
- A consulta do repositório deixou de usar uma JPQL com vários parâmetros opcionais (`:param is null`).
- Os filtros agora são montados dinamicamente com Criteria API, adicionando somente os predicados efetivamente informados. Isso evita problemas de inferência/tipagem de parâmetros nulos no PostgreSQL.

## Banco de dados
- Nenhuma migration foi alterada ou adicionada.
- Não é necessário recriar o banco nem apagar volumes.

## Instalação
Na pasta do projeto, execute:

```bash
docker compose up -d --build backend frontend
```

Confira os logs:

```bash
docker compose logs --tail=150 backend frontend
```

Não execute `docker compose down -v`.

## Limitação de validação deste pacote
O ambiente de preparação não conseguiu baixar as dependências do Angular e não possui Maven instalado. Portanto, o pacote foi revisado estruturalmente, mas o build Angular/Maven precisa ser confirmado no ambiente Docker do projeto.
