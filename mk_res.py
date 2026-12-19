import struct

def pad4(b): return b + b'\0'*((4-len(b)%4)%4)

def strpool(strings):
    data=b''; offs=[]
    for s in strings:
        offs.append(len(data))
        u=s.encode('utf-16le')
        data += struct.pack('<H', len(u)//2) + u + b'\0\0'
    data=pad4(data)
    size=28+4*len(strings)+len(data)
    out=struct.pack('<HHI',0x0001,28,size)
    out+=struct.pack('<IIIII', len(strings),0,0,28+4*len(strings),0)
    out+=b''.join(struct.pack('<I',o) for o in offs)
    out+=data
    return out

gpool = strpool(['res/drawable/ic_launcher.png'])
tpool = strpool(['drawable'])
kpool = strpool(['ic_launcher'])

ts = struct.pack('<HHI', 0x0202, 16, 20) + struct.pack('<BBHI', 1,0,0,1) + struct.pack('<I',0)
config = struct.pack('<I', 28) + b'\0'*24
hs = 20 + len(config)
entry = struct.pack('<HHI', 8, 0, 0) + struct.pack('<HBBI', 8, 0, 3, 0)
tc = struct.pack('<HHI', 0x0201, hs, hs+4+len(entry)) + struct.pack('<BBHI', 1,0,0,1) + struct.pack('<I', hs+4) + config + struct.pack('<I',0) + entry

pkgname='iflytek.sn.com'.encode('utf-16le')
name = pkgname + b'\0'*(256-len(pkgname))
ts_off = 288
key_off = 288 + len(tpool)
body = tpool + kpool + ts + tc
pkg = struct.pack('<HHI', 0x0200, 288, 288+len(body)) + struct.pack('<I',0x7f) + name + struct.pack('<IIIII', ts_off,1,key_off,1,0) + body
tbl = struct.pack('<HHI', 0x0002, 12, 12+len(gpool)+len(pkg)) + struct.pack('<I',1) + gpool + pkg
open('resources.arsc','wb').write(tbl)
print('resources.arsc', len(tbl))
