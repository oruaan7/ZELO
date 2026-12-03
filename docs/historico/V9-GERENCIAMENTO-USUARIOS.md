# V9 — Gerenciamento de usuários

## Funcionalidades
- Tela `/usuarios` protegida por `adminGuard` no Angular e `@PreAuthorize("hasRole('ADMIN')")` no backend.
- ADMIN pode listar e criar contas ADMIN/OPERADOR, alterar perfil, ativar/desativar e redefinir senha.
- Senhas armazenadas com BCrypt; mínimo de 12 caracteres.
- Alterações de perfil, status e senha incrementam `token_version`, invalidando tokens emitidos anteriormente.
- Não permite ao administrador autenticado remover seu próprio perfil ADMIN ou desativar sua própria conta.
- Exclusão de acessos também protegida no backend para ADMIN.
- Exclusões dos módulos existentes já exigem ADMIN.

## Banco de dados
Não há alteração estrutural nesta versão. A tabela `usuarios` já contém `role`, `ativo` e `token_version` desde as migrations existentes. Não foi criada nova migration.

## Instalação
Preserve o `.env` e os volumes. Extraia a V9 e execute:

```bash
docker compose up -d --build backend frontend
```

Entre com ADMIN e acesse `Gerenciar usuários` no menu lateral. Crie uma conta OPERADOR com senha inicial de pelo menos 12 caracteres.

## Observação de validação
O pacote foi verificado estruturalmente. A compilação Maven/Angular precisa ser confirmada no ambiente Docker do projeto, pois Maven e dependências Node não estão disponíveis neste ambiente.
