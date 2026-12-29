from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
ai=(base/'ArtificialLife.java').read_text().splitlines()
main=(base/'MainActivity.java').read_text().splitlines()
def put(name,s):
    (rep/name).write_text(s[:3600]+('\n...[cut]' if len(s)>3600 else ''))
put('idx_ai2.txt','\n'.join(f'{i+1}: [{len(ai[i])}] {ai[i][:120]}' for i in range(669,880) if i<len(ai)))
put('idx_main2.txt','\n'.join(f'{i+1}: [{len(main[i])}] {main[i][:170]}' for i in range(219,len(main))))
