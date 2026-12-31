import re
A = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
ls = open(A, encoding='utf-8').read().splitlines()
def show(term, before=2, after=12, maxhits=6):
    print('===== ' + term)
    n = 0
    for i, l in enumerate(ls):
        if term in l:
            n += 1
            print('--- line %d' % (i + 1))
            for j in range(max(0, i - before), min(len(ls), i + after + 1)):
                print('%d: %s' % (j + 1, ls[j][:260]))
            if n >= maxhits:
                break
show('moodVoice', 2, 18)
show('maybeRemark', 2, 24)
show('innerVoice', 2, 10)
show('rested', 2, 6)
show('void pause()', 0, 3)
show('lastNotice', 1, 3, 12)
raise SystemExit(1)
