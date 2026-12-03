# Autenticação Angular – Sistema de Portaria

A autenticação foi organizada em componentes e serviços separados:

- `auth.service.ts`: login, consulta do usuário autenticado e logout; guarda o JWT em `sessionStorage`.
- `auth.interceptor.ts`: adiciona `Authorization: Bearer <token>` às requisições HTTP, exceto ao login.
- `auth.guard.ts`: valida a sessão com `GET /api/auth/me` antes de liberar o painel e impede que usuários autenticados voltem à tela de login.
- `login.component.ts`: tela de autenticação com validação básica e mensagens de erro.
- `app.routes.ts`: rotas `/login` e `/`, com proteção por guards.
- `dashboard.component.ts`: painel existente, preservado e acessível após autenticação.

## Aplicar a atualização

Na pasta do projeto:

```bash
docker compose up -d --build frontend
```

Se o Compose não tiver um serviço chamado `frontend`, confira o nome do serviço com:

```bash
docker compose config --services
```

## Validar no navegador

1. Acesse `http://localhost:8088` (ou a porta publicada para o frontend no seu `compose.yaml`).
2. Sem sessão, a aplicação deve apresentar a tela de login.
3. Tente acessar diretamente a rota `/` sem token: deve redirecionar para `/login`.
4. Entre com o usuário e senha cadastrados no backend.
5. Após o login, o painel deve carregar e as chamadas para `/api/acessos` devem incluir o cabeçalho `Authorization: Bearer ...`.
6. Atualize a página: a sessão deve continuar válida enquanto o token estiver válido.
7. Clique em **Encerrar sessão**: o token deve ser removido e a aplicação deve voltar para `/login`.
8. Com token expirado/inválido, a validação de `/api/auth/me` deve limpar a sessão e redirecionar para o login.

O token fica em `sessionStorage`, portanto é removido ao encerrar a sessão ou fechar a aba do navegador.

> O arquivo `.env` local não faz parte deste pacote. Preserve o seu `.env` atual e não compartilhe senhas ou o segredo JWT.
