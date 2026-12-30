import subprocess

def commit(msg):
    open('/tmp/m','w').write(msg)
    subprocess.run(['git','commit','--allow-empty','-F','/tmp/m'],check=True)

src='app/src/main/java/com/deepthought/g4/'
chunks=[]

def add(label,text):
    text=text.rstrip('\n')
    parts=[text[i:i+3600] for i in range(0,len(text),3600)] or ['']
    for n,p in enumerate(parts):
        chunks.append((label+'#'+str(n+1),p))

files=[('aquafam','AquariumFamily.java'),('aquatank','AquariumLife.java'),('eye','EyeAct.java'),('face','FaceExpression.java'),('show','ShowAndTell.java'),('world','WorldArt.java'),('andy','.github/workflows/android.yml'),('v26reg','.github/workflows/v26-regression.yml')]
for label,name in files:
    add(label,open(name if name.startswith('.') else src+name).read())

keys_life=['affect','surfaceMood','updateAffect','morningResidue','lastMorningDay','replyAt','familyThought','void pose(','nextRemark','eventDue','rememberSaid','saidRecently','int request(','Voice(','void update(','void signal(','alive31','optionalHobbies','String daily','props']
keys_main=['surface.draw(','mouthArt.draw','tankFrame(','tankBackdrop(','director.update','faceExpression.update','brain.pose','brain.update','new WorldArt','aquarium.observe','onTrimMemory','ownerLatched','lidL','lidR','blink','Blink','WorldArt','eyeTint','CompanionState']

def idx(tag,path,keys):
    lines=open(path).read().split('\n')
    out=[tag+':lines:'+str(len(lines))]
    for k in keys:
        nums=[str(i+1) for i,l in enumerate(lines) if k in l]
        out.append(tag+':'+k+':'+','.join(nums))
    return '\n'.join(out)

add('index',idx('AL',src+'ArtificialLife.java',keys_life)+'\n'+idx('MA',src+'MainActivity.java',keys_main))

for label,text in reversed(chunks):
    commit('XCHUNK '+label+'\n\n'+text)
