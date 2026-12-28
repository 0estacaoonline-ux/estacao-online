#!/usr/bin/env python3
"""Reconstrói os arquivos binários do pacote a partir de assets_b64/ e confere SHA-256."""
import base64, hashlib, json
from pathlib import Path
ROOT=Path(__file__).resolve().parent
manifest=json.loads((ROOT/'assets-manifest.json').read_text(encoding='utf-8'))
count=0
for item in manifest['files']:
    encoded=item.get('encoded_path')
    if not encoded:
        continue
    src=(ROOT/encoded).resolve()
    dst=(ROOT/item['decoded_path']).resolve()
    if ROOT not in src.parents or ROOT not in dst.parents:
        raise SystemExit(f'Caminho inseguro no manifest: {item}')
    data=base64.b64decode(''.join(src.read_text(encoding='ascii').split()), validate=True)
    digest=hashlib.sha256(data).hexdigest()
    if digest != item['sha256'] or len(data) != item['bytes']:
        raise SystemExit(f'Integridade falhou: {item["decoded_path"]}')
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_bytes(data)
    count += 1
print(f'OK: {count} arquivos reconstruídos em assets/ com SHA-256 conferido.')
