import os,re,sys
root=sys.argv[1]; exts=tuple(sys.argv[2].split(','))
zh=re.compile(r'[一-鿿]'); vi=re.compile(r'[À-ỹ]'); q=re.compile(r'[A-Za-z]\?[a-z]')
strlit=re.compile(r'"((?:[^"\\\n]|\\.)*)"')
T=[0,0,0]
for dp,dn,fn in os.walk(root):
    for f in fn:
        if not f.endswith(exts): continue
        p=os.path.join(dp,f); t=open(p,encoding='utf8',errors='replace').read()
        if f.endswith('.java'):
            # strip comments
            t2=re.sub(r'//[^\n]*|/\*.*?\*/','',t,flags=re.S); lits=strlit.findall(t2)
        else: lits=re.findall(r'>([^<]+)<',t)
        a=sum(1 for s in lits if zh.search(s)); b=sum(1 for s in lits if vi.search(s)); c=sum(1 for s in lits if q.search(s) and not vi.search(s))
        T[0]+=a;T[1]+=b;T[2]+=c
        if a or c: print(f"{os.path.relpath(p,root)}: zh={a} vi={b} broken?={c}")
print('TOTAL zh',T[0],'vi',T[1],'broken?',T[2])
