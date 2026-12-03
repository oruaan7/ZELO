# Backups PostgreSQL do ZELO

- O serviço `backup` executa `pg_dump` diariamente às 02:00 no fuso `America/Sao_Paulo`.
- Os arquivos são gravados no volume Docker `postgres_backups` em formato custom (`.dump`).
- A retenção padrão é de 7 dias e pode ser alterada por `BACKUP_RETENTION_DAYS` no `.env`.
- O primeiro backup agendado ocorre no próximo horário de execução do cron.
- O cron envia a saída para o log do container; consulte com `docker compose logs --tail=100 backup`.
- Antes de renomear o arquivo temporário para `.dump`, o script valida o catálogo com `pg_restore --list`.
- Os arquivos são criados com permissões restritas (modo `600`) dentro do container.

## Executar backup manual

```bash
docker compose exec backup /usr/local/bin/backup.sh
```

## Listar backups

```bash
docker compose exec backup ls -lh /backups
```

## Restaurar backup (operação destrutiva no banco de destino)

1. Pare o backend para evitar gravações durante a restauração:

```bash
docker compose stop backend
```

2. Copie o arquivo desejado para o container do banco (substitua o nome do arquivo):

```bash
docker compose cp backup:/backups/zelo_AAAAMMDD_HHMMSS.dump database:/tmp/zelo_restore.dump
```

3. Restaure no banco configurado. `--clean --if-exists` remove objetos existentes antes de recriá-los; faça isso somente após confirmar que deseja substituir o conteúdo atual:

```bash
docker compose exec -T database sh -c 'pg_restore -U "$POSTGRES_USER" -d "$POSTGRES_DB" --clean --if-exists /tmp/zelo_restore.dump'
```

4. Inicie novamente o backend:

```bash
docker compose start backend
```

**Atenção:** restauração sobrescreve dados. Antes de restaurar, gere um backup manual do estado atual e confirme o arquivo de destino.
