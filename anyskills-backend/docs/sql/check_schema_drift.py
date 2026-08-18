import os
import re
import subprocess
from pathlib import Path

SCHEMA = Path(__file__).resolve().parents[3] / "database_schema.sql"
MYSQL = os.environ.get("MYSQL_BIN", "mysql")
MYSQL_HOST = os.environ.get("MYSQL_HOST", "127.0.0.1")
MYSQL_USER = os.environ.get("MYSQL_USER", "root")
MYSQL_DATABASE = os.environ.get("MYSQL_DATABASE", "yljn")

# 1. Parse authoritative schema CREATE TABLE blocks
text = SCHEMA.read_text(encoding="utf-8")
blocks = {}
for m in re.finditer(r"CREATE TABLE\s+`?(\w+)`?\s*\((.*?)\)\s*ENGINE", text, re.S):
    name = m.group(1)
    body = m.group(2)
    cols = []
    for line in body.split("\n"):
        line = line.strip()
        cm = re.match(r"`?(\w+)`?\s+(.*)", line)
        if not cm:
            continue
        col = cm.group(1).lower()
        # skip constraints
        if col in ("primary","key","unique","constraint","foreign","index","fulltext","check"):
            continue
        # strip backticks/quotes and leading punctuation
        cols.append(col)
    blocks[name] = cols

# 2. Live columns from information_schema
mysql_env = os.environ.copy()
if mysql_password := os.environ.get("MYSQL_PASSWORD"):
    mysql_env["MYSQL_PWD"] = mysql_password
out = subprocess.run(
    [MYSQL, "-h", MYSQL_HOST, "-u", MYSQL_USER, MYSQL_DATABASE, "-N", "-e",
     "SELECT TABLE_NAME, COLUMN_NAME FROM information_schema.columns "
     "WHERE table_schema = DATABASE() ORDER BY TABLE_NAME, ORDINAL_POSITION;"],
    capture_output=True, text=True, env=mysql_env)
if out.returncode != 0:
    raise SystemExit(out.stderr.strip() or "mysql schema query failed")
live = {}
for line in out.stdout.splitlines():
    line=line.strip()
    if not line: continue
    t,c = line.split("\t")
    live.setdefault(t.lower(), []).append(c.lower())

print("=== Tables in schema not in live (missing table) ===")
for t in blocks:
    if t not in live:
        print("  MISSING TABLE:", t)

print("=== Columns missing in live DB vs schema (need ALTER ADD) ===")
alter_lines = []
for t, cols in blocks.items():
    if t not in live: 
        continue
    missing = [c for c in cols if c not in live[t]]
    if missing:
        print(f"  {t}: {missing}")
        alter_lines.append((t, missing))

print("=== Columns in live DB but not in schema (extra) ===")
for t, cols in live.items():
    if t not in blocks: 
        print(f"  EXTRA TABLE: {t}")
        continue
    extra = [c for c in cols if c not in blocks[t]]
    if extra:
        print(f"  {t}: {extra}")

print("\nSUMMARY: tables_with_missing_cols =", len(alter_lines))
