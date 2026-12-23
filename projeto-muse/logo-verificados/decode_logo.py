import base64, hashlib, json, os
here=os.path.dirname(os.path.abspath(__file__))
man=json.load(open(os.path.join(here,"assets-manifest.json")))
for e in man["arquivos"]:
    data=base64.b64decode(open(os.path.join(here,e["codificado"]),"rb").read())
    assert hashlib.sha256(data).hexdigest()==e["sha256"], e["arquivo"]
    out=os.path.join(here,"assets",e["arquivo"])
    os.makedirs(os.path.dirname(out),exist_ok=True)
    open(out,"wb").write(data)
print("OK",len(man["arquivos"]),"arquivos do logo reconstruidos em assets/")
