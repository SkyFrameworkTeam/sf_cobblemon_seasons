"""Genera una estructura NBT vacía de 3x3x3 para las GameTests de Forge/NeoForge. Uso: python empty_structure.py <salida> <DataVersion>"""
import gzip, struct, sys

def s(t): b = t.encode('utf-8'); return struct.pack('>H', len(b)) + b
def tag(tid, name, payload): return bytes([tid]) + s(name) + payload
def int_list(name, values): return tag(9, name, bytes([3]) + struct.pack('>i', len(values)) + b''.join(struct.pack('>i', v) for v in values))
def empty_list(name): return tag(9, name, bytes([0]) + struct.pack('>i', 0))

body = int_list('size', [3, 3, 3]) + empty_list('blocks') + empty_list('palette') + empty_list('entities') + tag(3, 'DataVersion', struct.pack('>i', int(sys.argv[2])))
with gzip.open(sys.argv[1], 'wb') as f:
    f.write(tag(10, '', body + b'\x00'))
