# V8 — Segurança e integridade

## Alterações
- `ADMIN` é o único perfil autorizado a excluir visitantes autorizados, funcionários e prestadores de serviços. `OPERADOR` continua podendo consultar, cadastrar, editar e executar operações da portaria.
- CPF passa a ser verificado contra duplicidade nos cadastros de visitantes autorizados e prestadores de serviços, tanto na criação quanto na edição.
- Migration Flyway V4 adiciona `token_version` à tabela `usuarios`, com valor inicial 0.
- Tokens JWT passam a carregar a versão do token. A troca de senha incrementa essa versão, invalidando imediatamente os tokens anteriores do usuário.

## Instalação
Preserve o `.env` e os volumes do PostgreSQL. Execute:

```bash
docker compose up -d --build backend frontend
```

A migration V4 é aplicada automaticamente pelo Flyway. Não edite as migrations V1, V2 ou V3 e não execute `docker compose down -v`.

## Testes recomendados
1. Entrar com usuário ADMIN e confirmar que consegue excluir um cadastro de teste.
2. Entrar com usuário OPERADOR e confirmar que consegue cadastrar/editar, mas recebe HTTP 403 ao tentar excluir via API.
3. Tentar cadastrar CPF já utilizado na mesma categoria e confirmar a rejeição.
4. Abrir sessão em dois navegadores, alterar a senha em um deles e confirmar que o token antigo do outro deixa de funcionar (HTTP 401); entrar novamente com a nova senha.

## Limitações da validação
O pacote foi alterado e empacotado, mas não foi possível executar Maven/Docker neste ambiente. A verificação final de compilação e integração deve ser feita no ambiente do projeto.
