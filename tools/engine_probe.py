from pathlib import Path
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
(rep/'rep_list.txt').write_text('\n'.join(sorted(p.name for p in rep.iterdir()))[:1500])
(rep/'gradle.txt').write_text(Path('app/build.gradle').read_text()[:2500])
(rep/'android_yml.txt').write_text(Path('.github/workflows/android.yml').read_text()[:4200])
