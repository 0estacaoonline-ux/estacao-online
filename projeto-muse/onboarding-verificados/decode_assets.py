import base64,hashlib,json,os
base=os.path.dirname(os.path.abspath(__file__)); out=os.path.join(base,'assets'); os.makedirs(out,exist_ok=True)
for item in json.load(open(os.path.join(base,'assets-manifest.json')))['arquivos']:
 data=base64.b64decode(open(os.path.join(base,item['codificado']),'rb').read())
 assert hashlib.sha256(data).hexdigest()==item['sha256'], item['arquivo']
 open(os.path.join(out,item['arquivo']),'wb').write(data); print(item['arquivo'])
