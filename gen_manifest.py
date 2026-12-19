import struct

S=[]; SM={}
def si(s):
    if s in SM: return SM[s]
    i=len(S); S.append(s); SM[s]=i; return i

def pad4(b):
    return b + b'\0' * ((4 - len(b)%4) % 4)

def strpool():
    data=b''; offs=[]
    for s in S:
        offs.append(len(data))
        u=s.encode('utf-16le')
        data += struct.pack('<H', len(u)//2) + u + b'\0\0'
    data=pad4(data)
    size=28+4*len(S)+len(data)
    out=struct.pack('<HHI',0x0001,28,size)
    out+=struct.pack('<IIIII', len(S), 0, 0, 28+4*len(S), 0)
    out+=b''.join(struct.pack('<I',o) for o in offs)
    out+=data
    return out

def node(tag,size,line=1,comment=0xffffffff):
    return struct.pack('<HHIII', tag, 16, size, line, comment)

def start_ns(p,u):
    return node(0x0100,24)+struct.pack('<II',p,u)
def end_ns(p,u):
    return node(0x0101,24)+struct.pack('<II',p,u)

def start_el(ns,name,attrs):
    # attrs: list of (nsidx,nameidx,raw,type,data)
    n=len(attrs)
    ext=struct.pack('<IIHHHHHH', ns, name, 20, 20, n, 0,0,0)
    a=b''
    for (ans,an,raw,typ,dat) in attrs:
        a+=struct.pack('<IIIHBBI', ans, an, raw, 8, 0, typ, dat)
    size=16+len(ext)+len(a)
    return node(0x0102,size)+ext+a

def end_el(ns,name):
    return node(0x0103,24)+struct.pack('<II',ns,name)

ANDROID='http://schemas.android.com/apk/res/android'
NS_NO=0xffffffff

def astr(n, v):  # android attr, string value
    return (si(ANDROID), si(n), si(v), 0x03, si(v))
def aint(n, v):
    return (si(ANDROID), si(n), 0xffffffff, 0x10, v)
def abool(n, v):
    return (si(ANDROID), si(n), 0xffffffff, 0x12, 0xffffffff if v else 0)
def aref(n, r):
    return (si(ANDROID), si(n), 0xffffffff, 0x01, r)
def pstr(n, v):  # plain attr
    return (NS_NO, si(n), si(v), 0x03, si(v))

# strings first
i_and=si('android'); i_uri=si(ANDROID)

body=b''
body+=start_ns(i_and, i_uri)
# manifest
body+=start_el(NS_NO, si('manifest'), [pstr('package','iflytek.sn.com')])
# uses-sdk
body+=start_el(NS_NO, si('uses-sdk'), [aint('minSdkVersion',22), aint('targetSdkVersion',22)])
body+=end_el(NS_NO, si('uses-sdk'))
# uses-permission
body+=start_el(NS_NO, si('uses-permission'), [astr('name','android.permission.INTERNET')])
body+=end_el(NS_NO, si('uses-permission'))
# application
body+=start_el(NS_NO, si('application'), [astr('label','讯飞管控'), aref('icon', 0x7f010000), abool('debuggable', False)])
# activity
body+=start_el(NS_NO, si('activity'), [astr('name','.MainActivity'), astr('label','讯飞管控'), abool('exported', True)])
# intent-filter
body+=start_el(NS_NO, si('intent-filter'), [])
body+=start_el(NS_NO, si('action'), [astr('name','android.intent.action.MAIN')])
body+=end_el(NS_NO, si('action'))
body+=start_el(NS_NO, si('category'), [astr('name','android.intent.category.LAUNCHER')])
body+=end_el(NS_NO, si('category'))
body+=end_el(NS_NO, si('intent-filter'))
body+=end_el(NS_NO, si('activity'))
body+=end_el(NS_NO, si('application'))
body+=end_el(NS_NO, si('manifest'))
body+=end_ns(i_and, i_uri)

pool=strpool()
IDMAP={'icon':0x01010002,'name':0x01010003,'label':0x01010001,'exported':0x01010010,'minSdkVersion':0x0101020c,'targetSdkVersion':0x01010270,'debuggable':0x0101000f}
res=[IDMAP.get(x,0) for x in S]
resmap=struct.pack('<HHI',0x0180,8,8+4*len(res))+b''.join(struct.pack('<I',x) for x in res)
body=resmap+body
total=8+len(pool)+len(body)
header=struct.pack('<HHI', 0x0003, 8, total)
open('AndroidManifest.xml','wb').write(header+pool+body)
print('manifest bytes', total)
