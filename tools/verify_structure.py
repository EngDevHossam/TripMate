"""Dependency-free structural and SQLite schema checks; not a compiler."""
from pathlib import Path
import json, re, sqlite3, xml.etree.ElementTree as ET, zipfile
root=Path(__file__).resolve().parents[1]
ios=root/'iosApp'
raw=(ios/'TripMate.xcodeproj/project.pbxproj').read_text()
tokens=re.findall(r'"(?:\\.|[^"\\])*"|[{}();=,]|[A-Za-z0-9_.$<>/+-]+',raw[raw.index('{'):])
pos=0
def take():
    global pos
    t=tokens[pos];pos+=1;return t
def value():
    t=take()
    if t=='{':
        d={}
        while tokens[pos]!='}':
            k=take();k=json.loads(k) if k.startswith('"') else k
            assert take()=='=';d[k]=value();assert take()==';'
        take();return d
    if t=='(':
        a=[]
        while tokens[pos]!=')':
            a.append(value());assert take()==','
        take();return a
    return json.loads(t) if t.startswith('"') else t
p=value();assert pos==len(tokens)
o=p['objects']; proj=o[p['rootObject']]
for x in o.values():
    for key in ['children','targets','buildPhases','files','dependencies','buildConfigurations']:
        for ref in x.get(key,[]):assert ref in o
    for key in ['fileRef','buildConfigurationList','mainGroup','productRefGroup','target','targetProxy','containerPortal','remoteGlobalIDString','productReference']:
        if key in x:assert x[key] in o
for target in proj['targets']:
    t=o[target];sources=next(o[b] for b in t['buildPhases'] if o[b]['isa']=='PBXSourcesBuildPhase')
    expected={f.name for f in (ios/t['name']).glob('*.swift')}
    actual={o[o[f]['fileRef']]['path'] for f in sources['files']}
    assert actual==expected,(actual,expected)
    print(t['name'],len(actual),'Swift sources in build phase')
app=o[proj['targets'][0]]
assert o[app['buildPhases'][0]]['isa']=='PBXShellScriptBuildPhase'
assert ':shared:embedAndSignAppleFrameworkForXcode' in o[app['buildPhases'][0]]['shellScript']
for r in ET.parse(ios/'TripMate.xcodeproj/xcshareddata/xcschemes/TripMate.xcscheme').iter('BuildableReference'):
    assert r.attrib['BlueprintIdentifier'] in proj['targets']
for f in ios.rglob('Contents.json'):
    for image in json.loads(f.read_text()).get('images',[]):
        assert (f.parent/image['filename']).is_file()
ET.parse(root/'androidApp/src/main/AndroidManifest.xml')
ET.parse(root/'androidApp/src/main/res/values/styles.xml')
for icon in (root/'androidApp/src/main/res').glob('mipmap-*/ic_launcher.png'):
    assert icon.read_bytes().startswith(b'\x89PNG\r\n\x1a\n')
with zipfile.ZipFile(root/'gradle/wrapper/gradle-wrapper.jar') as z:
    assert 'org/gradle/wrapper/GradleWrapperMain.class' in z.namelist()
schema=(root/'shared/src/commonMain/sqldelight/com/rmztech/tripmate/db/Ledger.sq').read_text()
chunks=re.split(r'^([A-Za-z]+):\s*$',schema,flags=re.M)
db=sqlite3.connect(':memory:');db.executescript(chunks[0]);q=dict(zip(chunks[1::2],chunks[2::2]))
db.execute(q['upsertTrip'],('id','payload'));assert db.execute(q['allTrips']).fetchone()==('payload',)
db.execute(q['putPref'],('theme','Dark'));assert db.execute(q['pref'],('theme',)).fetchone()==('Dark',)
db.execute(q['deleteTrip'],('id',));assert db.execute(q['allTrips']).fetchall()==[]
print('SQLite schema + 5 query statements executed successfully (Python SQLite, not SQLDelight runtime).')
for path in ['androidApp/build.gradle.kts','shared/build.gradle.kts','README.md','.github/workflows/android.yml','.github/workflows/ios.yml']:
    assert (root/path).is_file()
print('Xcode project references, scheme, Gradle wrapper, XML, icons and root files passed static checks.')
