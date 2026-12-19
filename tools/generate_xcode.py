from pathlib import Path
import hashlib, json, xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1] / 'iosApp'
objects={}
def obj(key,isa,**kw):
    id=hashlib.sha1(key.encode()).hexdigest()[:24].upper()
    objects[id]={'isa':isa,**kw}
    return id
def fmt(v,depth=0):
    tab='\t'*depth
    if isinstance(v,dict): return '{\n'+''.join(tab+'\t'+json.dumps(k)+' = '+fmt(x,depth+1)+';\n' for k,x in v.items())+tab+'}'
    if isinstance(v,list): return '(\n'+''.join(tab+'\t'+fmt(x,depth+1)+',\n' for x in v)+tab+')'
    return json.dumps(str(v))
def config(name,settings):
    configs=[obj(name+build,'XCBuildConfiguration',name=build,buildSettings=settings | ({'ONLY_ACTIVE_ARCH':'YES','SWIFT_OPTIMIZATION_LEVEL':'-Onone','DEBUG_INFORMATION_FORMAT':'dwarf'} if build=='Debug' else {'ONLY_ACTIVE_ARCH':'NO','SWIFT_OPTIMIZATION_LEVEL':'-O','DEBUG_INFORMATION_FORMAT':'dwarf-with-dsym'})) for build in ['Debug','Release']]
    return obj(name+'list','XCConfigurationList',buildConfigurations=configs,defaultConfigurationIsVisible=0,defaultConfigurationName='Release')
def phase(key,isa,files,**kw):
    return obj(key,isa,buildActionMask=2147483647,files=files,runOnlyForDeploymentPostprocessing=0,**kw)
products=[];groups=[];targets=[]
base={'IPHONEOS_DEPLOYMENT_TARGET':'16.0','SDKROOT':'iphoneos','SWIFT_VERSION':'5.0','ENABLE_USER_SCRIPT_SANDBOXING':'NO','CLANG_ENABLE_MODULES':'YES','TARGETED_DEVICE_FAMILY':'1,2','CODE_SIGN_STYLE':'Automatic','GENERATE_INFOPLIST_FILE':'YES'}
for name,is_test in [('TripMate',False),('TripMateUITests',True)]:
    refs=[];builds=[]
    for file in sorted((root/name).glob('*.swift')):
        ref=obj(str(file.relative_to(root)),'PBXFileReference',lastKnownFileType='sourcecode.swift',path=file.name,sourceTree='<group>')
        refs.append(ref);builds.append(obj('build'+name+file.name,'PBXBuildFile',fileRef=ref))
    resources=[]
    if not is_test:
        ar=obj('assets','PBXFileReference',lastKnownFileType='folder.assetcatalog',path='Assets.xcassets',sourceTree='<group>')
        refs.append(ar);resources.append(obj('assetsbuild','PBXBuildFile',fileRef=ar))
    group=obj(name+'group' ,'PBXGroup',children=refs,path=name,sourceTree='<group>');groups.append(group)
    product=obj(name+'product','PBXFileReference',explicitFileType='wrapper.cfbundle' if is_test else 'wrapper.application',path=name+('.xctest' if is_test else '.app'),sourceTree='BUILT_PRODUCTS_DIR',includeInIndex=0);products.append(product)
    phases=[]
    if not is_test:
        script='''set -e
cd "$SRCROOT/.."
if [ -z "$JAVA_HOME" ] || ! "$JAVA_HOME/bin/java" -version 2>&1 | grep -q 'version "17\\.'; then
  export JAVA_HOME="$(/usr/libexec/java_home -v 17 2>/dev/null)" || { echo "error: Install JDK 17 and try again."; exit 1; }
fi
export PATH="$JAVA_HOME/bin:$PATH"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
./gradlew :shared:embedAndSignAppleFrameworkForXcode
'''
        phases.append(phase('embed','PBXShellScriptBuildPhase',[],name='Build Kotlin shared framework',shellPath='/bin/sh',shellScript=script,alwaysOutOfDate=1,inputPaths=[],outputPaths=[]))
    phases += [phase(name+'sources','PBXSourcesBuildPhase',builds),phase(name+'frameworks','PBXFrameworksBuildPhase',[]),phase(name+'resources','PBXResourcesBuildPhase',resources)]
    settings=base | {'PRODUCT_NAME':'$(TARGET_NAME)','PRODUCT_BUNDLE_IDENTIFIER':'com.rmztech.tripmate'+('.uitests' if is_test else ''),'MARKETING_VERSION':'1.0','CURRENT_PROJECT_VERSION':'1','SUPPORTED_PLATFORMS':'iphoneos iphonesimulator'}
    if is_test: settings['TEST_TARGET_NAME']='TripMate'
    else: settings |= {'ASSETCATALOG_COMPILER_APPICON_NAME':'AppIcon','INFOPLIST_KEY_UILaunchScreen_Generation':'YES','INFOPLIST_KEY_UIApplicationSceneManifest_Generation':'YES','FRAMEWORK_SEARCH_PATHS':['$(inherited)','$(SRCROOT)/../shared/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)'],'OTHER_LDFLAGS':['$(inherited)','-framework','Shared','-lsqlite3']}
    target=obj(name+'target','PBXNativeTarget',buildConfigurationList=config(name,settings),buildPhases=phases,buildRules=[],dependencies=[],name=name,productName=name,productReference=product,productType='com.apple.product-type.bundle.ui-testing' if is_test else 'com.apple.product-type.application')
    targets.append(target)
product_group=obj('products','PBXGroup',children=products,name='Products',sourceTree='<group>')
main=obj('main','PBXGroup',children=groups+[product_group],sourceTree='<group>')
project=obj('project','PBXProject',attributes={'LastSwiftUpdateCheck':1520,'LastUpgradeCheck':1520,'TargetAttributes':{targets[0]:{'CreatedOnToolsVersion':'15.2'},targets[1]:{'CreatedOnToolsVersion':'15.2','TestTargetID':targets[0]}}},buildConfigurationList=config('project',base),compatibilityVersion='Xcode 14.0',developmentRegion='en',hasScannedForEncodings=0,knownRegions=['en','Base'],mainGroup=main,productRefGroup=product_group,projectDirPath='',projectRoot='',targets=targets)
proxy=obj('proxy','PBXContainerItemProxy',containerPortal=project,proxyType=1,remoteGlobalIDString=targets[0],remoteInfo='TripMate')
dep=obj('dep','PBXTargetDependency',target=targets[0],targetProxy=proxy)
objects[targets[1]]['dependencies']=[dep]
p=root/'TripMate.xcodeproj';p.mkdir(exist_ok=True)
(p/'project.pbxproj').write_text('// !$*UTF8*$!\n'+fmt({'archiveVersion':1,'classes':{},'objectVersion':56,'objects':objects,'rootObject':project})+'\n')
scheme=ET.Element('Scheme',LastUpgradeVersion='1520',version='1.7')
def reference(parent,i):
    name=['TripMate','TripMateUITests'][i]; ET.SubElement(parent,'BuildableReference',BuildableIdentifier='primary',BlueprintIdentifier=targets[i],BuildableName=name+('.app' if i==0 else '.xctest'),BlueprintName=name,ReferencedContainer='container:TripMate.xcodeproj')
build=ET.SubElement(scheme,'BuildAction',parallelizeBuildables='YES',buildImplicitDependencies='YES')
entries=ET.SubElement(build,'BuildActionEntries')
for i in [0,1]:
    e=ET.SubElement(entries,'BuildActionEntry',buildForTesting='YES',buildForRunning='YES' if i==0 else 'NO',buildForProfiling='YES' if i==0 else 'NO',buildForArchiving='YES' if i==0 else 'NO',buildForAnalyzing='YES');reference(e,i)
test=ET.SubElement(scheme,'TestAction',buildConfiguration='Debug',selectedDebuggerIdentifier='Xcode.DebuggerFoundation.Debugger.LLDB',selectedLauncherIdentifier='Xcode.DebuggerFoundation.Launcher.LLDB',shouldUseLaunchSchemeArgsEnv='YES')
reference(ET.SubElement(ET.SubElement(test,'Testables'),'TestableReference',skipped='NO'),1)
launch=ET.SubElement(scheme,'LaunchAction',buildConfiguration='Debug',selectedDebuggerIdentifier='Xcode.DebuggerFoundation.Debugger.LLDB',selectedLauncherIdentifier='Xcode.DebuggerFoundation.Launcher.LLDB',launchStyle='0',useCustomWorkingDirectory='NO',ignoresPersistentStateOnLaunch='NO',debugDocumentVersioning='YES',allowLocationSimulation='YES')
reference(ET.SubElement(launch,'BuildableProductRunnable',runnableDebuggingMode='0'),0)
profile=ET.SubElement(scheme,'ProfileAction',buildConfiguration='Release',shouldUseLaunchSchemeArgsEnv='YES',useCustomWorkingDirectory='NO');reference(ET.SubElement(profile,'BuildableProductRunnable',runnableDebuggingMode='0'),0)
ET.SubElement(scheme,'AnalyzeAction',buildConfiguration='Debug');ET.SubElement(scheme,'ArchiveAction',buildConfiguration='Release',revealArchiveInOrganizer='YES')
d=p/'xcshareddata/xcschemes';d.mkdir(parents=True,exist_ok=True);ET.indent(scheme);ET.ElementTree(scheme).write(d/'TripMate.xcscheme',encoding='UTF-8',xml_declaration=True)
print('Xcode project generated:',len(objects),'objects')
