from lib import edit
def run():
 edit('app/build.gradle',[('versionCode 41','versionCode 42'),("versionName '0.26.5'","versionName '0.26.6'")])
