# ZELO — Gestão Inteligente

Plataforma web para gestão de acessos, pessoas e operações, com autenticação por perfil e auditoria de atividades.

**Identidade do produto:** ZELO  
**Assinatura:** Controle • Segurança • Tranquilidade

A interface utiliza identidade corporativa moderna e tecnológica, com tema claro padrão e opção de tema escuro. A preferência de tema é salva localmente no navegador.

> **Status:** ZELO — endurecimento de segurança, validações de API, auditoria limitada, testes unitários iniciais e preparação de publicação. A validação final deve ocorrer no ambiente Docker do projeto antes de qualquer uso operacional.

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Frontend | Angular 22.0.5, TypeScript, Nginx |
| Backend | Java 21, Spring Boot 3.5.6, Spring Security, Spring Data JPA, Maven |
| Banco de dados | PostgreSQL 17 |
| Migrações | Flyway |
| Containers | Docker e Docker Compose |
| Autenticação | JWT e senhas com BCrypt |

## Funcionalidades

- **Controle de acessos:** registro de entrada e saída, histórico, filtros, indicadores, edição e exclusão.
- **Visitantes autorizados:** cadastro, consulta, edição e controle de situação/período.
- **Encomendas:** registro de recebimento e retirada.
- **Funcionários:** cadastro, consulta, edição e controle de situação.
- **Prestadores de serviços:** cadastro, consulta, edição e controle de situação.
- **Controle de chaves:** cadastro, empréstimo, devolução e histórico de movimentações.
- **Autenticação:** login, JWT, alteração de senha e controle de sessão.
- **Usuários:** gerenciamento de contas, redefinição de senha, ativação/desativação e perfis ADMIN/OPERADOR.
- **Auditoria:** registro de operações HTTP e consulta restrita ao perfil ADMIN, com filtros disponíveis na API/tela.

As permissões são aplicadas no backend; ocultar uma opção na interface não substitui a autorização da API.

## Estrutura do repositório

```text
.
├── backend/                 # API Spring Boot e migrations Flyway
├── frontend/                # Aplicação Angular e configuração Nginx
├── database/                # Notas sobre o banco de dados
├── docs/historico/          # Notas das etapas e correções anteriores
├── tools/                   # Ferramenta de importação do SQLite legado
├── .postman/                # Configurações auxiliares do Postman
├── compose.yaml             # Serviços Docker
├── .env.example             # Modelo de variáveis (sem credenciais válidas)
└── README.md
```

## Pré-requisitos

- Git.
- Docker Desktop com Docker Compose v2 (Windows, macOS ou Linux).
- Para executar a ferramenta de importação legada: Python 3 e `psycopg[binary]`.

Não é necessário instalar Java, Maven, Node ou Angular CLI na máquina para executar pelo Docker Compose: os Dockerfiles constroem as imagens com as ferramentas necessárias.

## Configuração e execução

1. Clone o repositório e entre na pasta:

   ```bash
   git clone <URL_DO_REPOSITORIO>
   cd <PASTA_DO_REPOSITORIO>
   ```

2. Crie seu arquivo local de variáveis:

   **Git Bash / Linux / macOS:**

   ```bash
   cp .env.example .env
   ```

   **Windows PowerShell:**

   ```powershell
   Copy-Item .env.example .env
   ```

3. Edite `.env`. Defina senhas fortes e exclusivas para `POSTGRES_PASSWORD` e `PORTARIA_ADMIN_PASSWORD`. Gere uma chave JWT própria em Base64 com `openssl rand -base64 32` e coloque o resultado em `PORTARIA_JWT_SECRET`.

   O usuário ADMIN é criado automaticamente na primeira inicialização, usando `PORTARIA_ADMIN_USERNAME` e `PORTARIA_ADMIN_PASSWORD`. Se já existir um usuário com esse nome no banco, o bootstrap não redefine sua senha.

4. Construa e inicie os containers:

   ```bash
   docker compose up -d --build
   ```

5. Acesse `http://localhost:8088` (ou `http://localhost:<PORTARIA_PORT>` se alterou a porta no `.env`).

O backend e o PostgreSQL não publicam portas no host por padrão. O frontend encaminha as chamadas `/api` para o backend pela rede interna do Compose.

## Comandos Docker úteis

```bash
# Verificar os containers
docker compose ps

# Acompanhar logs
docker compose logs -f frontend backend

docker compose logs -f database

# Parar os serviços, preservando os dados
docker compose down

# Reconstruir as imagens
docker compose up -d --build
```

**Atenção aos dados:** o PostgreSQL utiliza o volume Docker `postgres_data`. `docker compose down` preserva esse volume. Não execute `docker compose down -v` se deseja manter o banco. Um volume Docker não substitui backup; configure cópias de segurança e teste a restauração.

## Banco de dados e migrations

As migrations Flyway ficam em `backend/src/main/resources/db/migration/` e são executadas pelo backend na inicialização. As migrations existentes são:

- `V1__criar_estrutura.sql` — estrutura inicial de acessos e configurações.
- `V2__modulos_complementares_portaria.sql` — módulos complementares.
- `V3__autenticacao_usuarios.sql` — usuários e autenticação.
- `V4__controle_versao_token.sql` — versão de token por usuário.
- `V5__auditoria_atividades.sql` — registros de auditoria.

Não edite migrations que já foram aplicadas em um banco existente. Para alterações futuras, crie uma nova migration com o próximo número disponível.

### DBeaver (opcional)

A porta do PostgreSQL não é publicada no host por padrão. Para acesso local pelo DBeaver, adicione temporariamente ao serviço `database` em `compose.yaml`:

```yaml
    ports:
      - "127.0.0.1:5433:5432"
```

Depois execute `docker compose up -d database` e conecte com host `localhost`, porta `5433` e os valores de banco, usuário e senha do `.env`. Não exponha a porta do banco publicamente.

## Importação do SQLite legado (opcional)

O script `tools/importar_sqlite.py` importa registros de acessos e configurações do banco SQLite antigo para o PostgreSQL. Ele não substitui um plano de migração validado.

1. Faça cópias de segurança dos bancos de origem e destino.
2. Execute primeiro em ambiente de teste.
3. Instale a dependência:

   ```bash
   python -m pip install "psycopg[binary]"
   ```

4. Consulte os parâmetros:

   ```bash
   python tools/importar_sqlite.py --help
   ```

5. Confira os dados importados, os IDs, datas, acessos em aberto e totais antes de utilizar o banco.

Não adicione ao Git arquivos SQLite, dumps, backups ou dados pessoais reais.

## Segurança e publicação

- As rotas de gerenciamento de usuários e auditoria exigem perfil `ADMIN`; a exclusão de registros nos módulos também permanece restrita conforme as regras dos controllers.
- O backend impede desativar ou rebaixar o último administrador ativo.
- Alterações de perfil, status e senha incrementam a versão do token e invalidam sessões anteriores.
- A chave JWT deve ser Base64 e conter pelo menos 256 bits; a validade configurada deve ser de pelo menos 60 segundos.
- A API retorna mensagens genéricas para falhas internas, sem expor detalhes técnicos ao cliente; os detalhes permanecem nos logs do backend.
- A consulta de auditoria retorna no máximo os 500 registros mais recentes que correspondem aos filtros.
- A listagem de acessos aceita páginas de até 200 registros e rejeita intervalos de datas inválidos.
- O Nginx adiciona cabeçalhos básicos de proteção contra MIME sniffing, framing e políticas excessivas de recursos do navegador.
- O serviço de backup valida o arquivo com `pg_restore --list` antes de publicá-lo e grava arquivos com permissões restritas ao usuário do container.


- Nunca versione `.env`, senhas, tokens, chaves privadas ou dados reais de moradores/visitantes.
- O `.env.example` contém apenas valores de demonstração; substitua-os antes de iniciar o sistema.
- Não utilize credenciais de demonstração em produção.
- Restrinja o acesso ao repositório e aos ambientes conforme a política da organização.
- Antes de uso real, revise LGPD, retenção de dados, backup/restauração, monitoramento, HTTPS e políticas de acesso.
- A auditoria registra informações de requisições; revise os dados coletados e a política de retenção de acordo com a finalidade operacional.

## Testes

O backend possui testes unitários para validação de JWT, paginação/filtros de acessos, validação de CPF/período de visitantes e proteção do último administrador. Execute os testes em ambiente com Maven e Java 21:

```bash
cd backend
mvn test
```

A imagem do backend executa `mvn package` durante o build Docker, incluindo a suíte de testes unitários. Assim, `docker compose build backend frontend` valida os testes e a compilação do backend no ambiente Maven do container. Os testes automatizados do Angular e os testes de integração com PostgreSQL ainda devem ser ampliados.

## Histórico de desenvolvimento

As notas das etapas anteriores estão em `docs/historico/`. A versão de referência atual é a V13.

## Publicar no GitHub

Crie no GitHub um repositório vazio (sem README, `.gitignore` ou licença inicial). Na pasta raiz deste projeto, revise os arquivos e execute:

```bash
git init
git branch -M main
git status --short
```

Confirme que `.env` e arquivos de banco/dump não aparecem na lista. O arquivo `.env.example` deve aparecer e pode ser versionado. Em seguida:

```bash
git add .
git status
git commit -m "chore: prepara projeto para publicacao no GitHub"
git remote add origin https://github.com/SEU_USUARIO/NOME_DO_REPOSITORIO.git
git push -u origin main
```

Substitua a URL pelo endereço real do repositório. Se já existir um repositório Git configurado, não execute `git init` nem adicione outro `origin`: confira `git remote -v` e adapte os comandos. Nunca force o push sobre um histórico existente sem antes conferir o conteúdo remoto.

## ZELO V12 — operação e continuidade

- Painel de acessos ainda abertos (até 100 registros mais recentes por antiguidade).
- Alertas de acessos sem saída após limite configurável na interface (4, 8, 12, 24 ou 48 horas); alertas não encerram acessos.
- Indicadores de entradas agregados por dia, semana ou mês e ranking dos cinco horários de maior fluxo no período.
- Atalhos operacionais e central de alertas no dashboard.
- Serviço Docker de backup PostgreSQL diário às 02:00 (America/Sao_Paulo), retenção padrão de 7 dias.
- Instruções de backup/restauração em `backup/README.md`.

Para ativar o serviço de backup ao atualizar, use `docker compose up -d --build`. O serviço `backup` utiliza um volume separado (`postgres_backups`); não remova volumes existentes.


## ZELO V13 — segurança e qualidade técnica

- Revisão do controle de acesso no backend e proteção contra remoção do último administrador ativo.
- Validação de tamanho de página, intervalo de datas e parâmetros da API.
- Otimização da verificação de acessos duplicados com consultas de existência no PostgreSQL.
- Tratamento padronizado de erros e registro seguro de falhas internas.
- Limite de 500 resultados na consulta de auditoria para evitar respostas sem limite.
- Testes unitários iniciais para JWT, acessos, CPF, validade de visitantes e administração de usuários.
- Cabeçalhos HTTP de segurança no Nginx.
- Backup validado antes da gravação definitiva, com permissões restritas e logs visíveis em `docker compose logs backup`.
- Nenhuma migration nova foi criada; V1–V5 permanecem inalteradas.
