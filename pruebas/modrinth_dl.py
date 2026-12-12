"""Descarga archivos de Modrinth por id de versión. Uso: python -I modrinth_dl.py <carpeta> <idVersion> [<idVersion>...]"""
import json, os, sys, urllib.request

UA = {'User-Agent': 'sf-mods-test/1.0'}


def get(url, raw=False):
    data = urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=120).read()
    return data if raw else json.loads(data)


out = sys.argv[1]
os.makedirs(out, exist_ok=True)
for version_id in sys.argv[2:]:
    version = get(f'https://api.modrinth.com/v2/version/{version_id}')
    files = [f for f in version['files'] if f['primary']] or version['files']
    target = os.path.join(out, files[0]['filename'])
    if not os.path.exists(target):
        with open(target, 'wb') as fh:
            fh.write(get(files[0]['url'], True))
    print(files[0]['filename'])
