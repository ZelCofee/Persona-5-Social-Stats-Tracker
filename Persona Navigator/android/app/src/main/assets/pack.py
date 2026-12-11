#!/usr/bin/env python3
"""Empacota bake_out.json em velvet_room.js (+ velvet_room_ref.js com o Igor estático da sala, só p/ o editor).
Uso: pack.py bake_out.json textures/ saida_dir [maxTex]"""
import json, sys, base64, io, os
import numpy as np
from PIL import Image
src, texdir, outdir = sys.argv[1:4]; MAXT = int(sys.argv[4]) if len(sys.argv) > 4 else 512
d = json.load(open(src))
def b64a(s, dt): return np.frombuffer(base64.b64decode(s), dtype=dt)

def pack(gin, var, extra):
    blob = bytearray(); groups = []; textures = {}
    def align():
        while len(blob) % 4: blob.append(0)
    for g in gin:
        n = g['n']; P = b64a(g['pos'], '<f4').reshape(n*3, 3); U = b64a(g['uv'], '<f4').reshape(n*3, 2)
        V = np.ascontiguousarray(np.concatenate([P, U], 1))
        view = V.view(np.dtype((np.void, V.dtype.itemsize*V.shape[1]))).ravel()
        _, first, inv = np.unique(view, return_index=True, return_inverse=True)
        order = np.argsort(first); remap = np.empty_like(order); remap[order] = np.arange(len(order))
        Vu = V[first[order]]; idx = remap[inv.ravel()].astype(np.uint32)
        T = idx.reshape(-1, 3); T = T[(T[:,0]!=T[:,1])&(T[:,1]!=T[:,2])&(T[:,0]!=T[:,2])]
        nv = len(Vu); small = nv < 65536; idx = T.reshape(-1).astype('<u2' if small else '<u4')
        align(); po = len(blob); blob += Vu[:, :3].astype('<f4').tobytes()
        align(); uo = len(blob); blob += Vu[:, 3:].astype('<f4').tobytes()
        align(); io_ = len(blob); blob += idx.tobytes()
        groups.append(dict(tex=g['tex'], color=g['color'], opacity=g['opacity'], transparent=g['transparent'], kind=g['kind'],
                           hasMap=g['hasMap'], nv=nv, ni=len(idx), po=po, uo=uo, io=io_, i32=not small))
        if g['tex'] and g['tex'] not in textures:
            im = Image.open(f"{texdir}/{g['tex']}.png").convert('RGBA'); w, h = im.size
            s = min(1, MAXT / max(w, h))
            if s < 1: im = im.resize((max(1, round(w*s)), max(1, round(h*s))), Image.LANCZOS)
            a = np.array(im)[:, :, 3]; buf = io.BytesIO()
            if a.min() == 255: im.convert('RGB').save(buf, 'JPEG', quality=82, optimize=True); mime = 'jpeg'
            else: im.save(buf, 'PNG', optimize=True); mime = 'png'
            textures[g['tex']] = f"data:image/{mime};base64," + base64.b64encode(buf.getvalue()).decode()
    meta = dict(v=1, groups=groups, **extra)
    js = f"window.{var}=" + json.dumps(meta, separators=(',', ':')) + f";\nwindow.{var}.bin=\"" + base64.b64encode(bytes(blob)).decode() + f"\";\nwindow.{var}.tex=" + json.dumps(textures, separators=(',', ':')) + ";\n"
    return js, sum(g['ni'] for g in groups)//3, len(blob), sum(len(v) for v in textures.values())

for var, fn, sel, extra in (('VR_ROOM', 'velvet_room.js', False, dict(allow=d['allow'], stats=d['stats'])), ('VR_ROOM_REF', 'velvet_room_ref.js', True, {})):
    js, tris, nb, nt = pack([g for g in d['groups'] if bool(g.get('ref')) == sel], var, extra)
    open(os.path.join(outdir, fn), 'w').write(js)
    print(f"{fn}: tris={tris} bin={nb/1e6:.2f}MB tex={nt/1e6:.2f}MB total={len(js)/1e6:.2f}MB")
