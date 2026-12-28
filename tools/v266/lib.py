import io
def edit(path,pairs):
    s=io.open(path,encoding='utf-8').read()
    for old,new in pairs:
        n=s.count(old)
        assert n==1,(path,old[:90],n)
        s=s.replace(old,new,1)
    io.open(path,'w',encoding='utf-8',newline='').write(s)
