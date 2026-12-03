#!/usr/bin/env python3
"""Importa acessos/configuracoes do SQLite legado para PostgreSQL sem apagar dados."""
import argparse, sqlite3, sys
from datetime import datetime
try:
 import psycopg
except ImportError:
 sys.exit('Dependência ausente. Instale com: python -m pip install "psycopg[binary]"')
TIPOS={'Visitante':'VISITANTE','Morador':'MORADOR','Entregador':'ENTREGADOR','Funcionário':'FUNCIONARIO','Funcionario':'FUNCIONARIO','VISITANTE':'VISITANTE','MORADOR':'MORADOR','ENTREGADOR':'ENTREGADOR','FUNCIONARIO':'FUNCIONARIO'}
def ts(v):
 if not v:return None
 d=datetime.fromisoformat(v)
 if d.tzinfo is None: d=d.astimezone()
 return d
p=argparse.ArgumentParser();p.add_argument('--sqlite',required=True);p.add_argument('--dsn',required=True);a=p.parse_args()
src=sqlite3.connect(a.sqlite);src.row_factory=sqlite3.Row
try:
 rows=src.execute('SELECT id,nome,tipo,entrada,saida,destino,pessoa_visitada,motivo,observacoes FROM acessos ORDER BY id').fetchall()
 configs=src.execute('SELECT chave,valor FROM configuracoes').fetchall() if src.execute("SELECT 1 FROM sqlite_master WHERE type='table' AND name='configuracoes'").fetchone() else []
 with psycopg.connect(a.dsn) as dst:
  with dst.cursor() as cur:
   inseridos=0; ignorados=0
   for r in rows:
    tipo=TIPOS.get(r['tipo'])
    if not tipo: raise ValueError(f"Tipo não reconhecido no registro {r['id']}: {r['tipo']}")
    cur.execute("INSERT INTO acessos(id,nome,tipo,entrada,saida,destino,pessoa_visitada,motivo,observacoes) VALUES(%s,%s,%s,%s,%s,%s,%s,%s,%s) ON CONFLICT(id) DO NOTHING",(r['id'],r['nome'],tipo,ts(r['entrada']),ts(r['saida']),r['destino'] or '',r['pessoa_visitada'] or '',r['motivo'] or '',r['observacoes'] or ''))
    if cur.rowcount: inseridos+=1
    else: ignorados+=1
   for r in configs: cur.execute('INSERT INTO configuracoes(chave,valor) VALUES(%s,%s) ON CONFLICT(chave) DO UPDATE SET valor=EXCLUDED.valor',(r['chave'],r['valor']))
   cur.execute("SELECT setval(pg_get_serial_sequence('acessos','id'), GREATEST(COALESCE((SELECT MAX(id) FROM acessos),1),1), EXISTS(SELECT 1 FROM acessos))")
  dst.commit()
 print(f'Importação concluída. Inseridos: {inseridos}; IDs já existentes ignorados: {ignorados}; configurações processadas: {len(configs)}.')
finally: src.close()
