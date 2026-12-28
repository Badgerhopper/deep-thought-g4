from lib import edit
P='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
def run():
 edit(P,[(r'''record("Paid off a two-part thought: "+line);life.put("alive24.remarks",life.num("alive24.remarks",0)+1);''',r'''record("Paid off a two-part thought: "+line);''')])
