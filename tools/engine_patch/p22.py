c=S['new'].count('a.known=true;');S['new']=S['new'].replace('a.known=true;','a.owner=true;')
c2=S['new'].count('e.known=true;');S['new']=S['new'].replace('e.known=true;','e.owner=true;')
assert c==1 and c2==1,(c,c2)
