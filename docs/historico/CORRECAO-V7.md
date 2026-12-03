# Correção V7 — atualização automática dos módulos

Esta atualização corrige a atualização das listagens após operações nos módulos e a consulta do histórico de chaves.

## Arquivos alterados
- `frontend/src/app/modulos.component.ts`
- `backend/src/main/java/br/com/portaria/repository/MovimentacaoChaveRepository.java`

## O que foi corrigido
- Após cadastrar, editar, excluir, receber/retirar encomenda ou emprestar/devolver chave, a aba ativa é consultada novamente automaticamente.
- A atualização das chaves e do histórico usa resultados independentes; uma falha de consulta não impede a outra lista de ser atualizada.
- A interface não apresenta mais uma falha de atualização como se a operação de gravação tivesse falhado. Se a API confirmar a gravação, a mensagem informa que a operação foi concluída mesmo que a consulta posterior falhe.
- Operações concorrentes por cliques repetidos são bloqueadas enquanto uma requisição está em andamento.
- O repositório do histórico carrega a relação `chave` com `EntityGraph`, evitando acesso a associação LAZY depois do encerramento da transação (`open-in-view: false`).

## Instalação
Extraia os arquivos sobre o projeto atual, preservando o arquivo `.env` já existente. Não apague volumes nem recrie o banco.

Na pasta que contém `compose.yaml`, execute:

```bash
docker compose up -d --build backend frontend
```

Depois confira:

```bash
docker compose logs --tail=100 backend frontend
```

Não execute `docker compose down -v`. Esta correção não altera migrations nem exige alteração no banco de dados.
