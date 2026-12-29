from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
t=Path('tests/com/deepthought/g4/V26CompanionRegression.java').read_text().splitlines()
(rep/'test_voice2.txt').write_text('\n'.join(f'{i+1}: {t[i][:300]}' for i in range(429,min(545,len(t)))))
