"""Applies the Trio dial changes to the unpacked 3.0.4 RC5 app. Run through build.sh."""
import re,shutil,os
ROOT=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A=os.path.join(ROOT,'build','apk','')
shutil.rmtree(A,ignore_errors=True); shutil.copytree(os.path.join(ROOT,'build','apk_orig'),A); W=A+'smali/com/orbitcircles/widget/'; T='Lcom/orbitcircles/widget/Trio;->'; G='Lcom/orbitcircles/widget/DialGeometry;'; S='Lcom/orbitcircles/widget/State;'; C='Landroid/content/Context;'
def ed(p,*subs):
    s=open(p).read()
    for a,b in subs:
        assert s.count(a)==1,(p,s.count(a),a[:90]); s=s.replace(a,b)
    open(p,'w').write(s)
def head(sig,loc,code): return (f'.method {sig}\n    .locals {loc}\n', f'.method {sig}\n    .locals {loc}\n\n{code}\n    :trio_no\n')
def geo(sig,loc,call,args,ret='return'): return head(sig,loc,f'''    invoke-static {{p0}}, {T}is({G})Z
    move-result v0
    if-eqz v0, :trio_no
    invoke-static {{{args}}}, {T}{call}
    move-result v0
    return v0''')
ed(W+'DialGeometry.smali',
 geo('batteryNavX(I)F',2,f'navX({G}I)F','p0, p1'), geo('batteryNavY()F',3,f'navY({G})F','p0'),
 geo('dateHeight()F',2,f'dateHeight({G})F','p0'), geo('dateSize(I)F',2,f'dateSize({G}I)F','p0, p1'),
 geo('dateTop()F',3,f'dateTop({G})F','p0'), geo('timeHeight()F',2,f'timeHeight({G})F','p0'),
 geo('timeSize(I)F',2,f'timeSize({G}I)F','p0, p1'), geo('timeTop(Z)F',2,f'timeTop({G})F','p0'),
 geo('toggleY()F',3,f'toggleY({G})F','p0'))
FL='Lcom/orbitcircles/widget/FreeLayout;'; RS='Lcom/orbitcircles/widget/FreeLayout$Resolved;'
def ren(p,sig_old,sig_new,wrapper):
    s=open(p).read(); a=f'.method {sig_old}\n'; assert s.count(a)==1,(p,sig_old,s.count(a))
    open(p,'w').write(s.replace(a,f'.method {sig_new}\n')+'\n'+wrapper+'\n')
ed(W+'State.smali', head(f'geometryFor(FFZZI){G}',11,f"""    if-eqz p3, :trio_no
    move-object v0, p0
    move v1, p1
    move v2, p2
    move/from16 v3, p5
    invoke-static {{v0, v1, v2, v3}}, {T}compact({S}FFI){G}
    move-result-object v0
    if-eqz v0, :trio_no
    return-object v0"""),
 head(f'geometry(FFZZ){G}',12,f"""    iget v0, p0, {S}->layout:I
    const/4 v1, 0x4
    if-ne v0, v1, :trio_no
    move-object v0, p0
    move v1, p1
    move v2, p2
    move v3, p3
    move/from16 v4, p4
    move/from16 v5, p4
    invoke-virtual/range {{v0 .. v5}}, {S}->geometryFor(FFZZI){G}
    move-result-object v0
    return-object v0"""),
 ("""    const-string v0, "dial_layout"

    invoke-interface {v2, v0, v7}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    invoke-static {v0, v7, v11}, Lcom/orbitcircles/widget/WidgetStyle;->clamp(III)I
""","""    const-string v0, "dial_layout"

    const/4 v4, 0x4

    invoke-interface {v2, v0, v4}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    invoke-static {v0, v7, v4}, Lcom/orbitcircles/widget/WidgetStyle;->clamp(III)I
"""),
 ("""    const-string v0, "clock_font"

    invoke-interface {v2, v0, v7}""","""    const-string v0, "clock_font"

    const/4 v4, 0x1

    invoke-interface {v2, v0, v4}"""),
 ("""    const-string v0, "ring_mode"

    invoke-interface {v2, v0, v7}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    const/4 v12, 0x2
""","""    const-string v0, "ring_mode"

    const/4 v12, 0x1

    invoke-interface {v2, v0, v12}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    const/4 v12, 0x2
"""),
 ("""    const-string v0, "ring_start"

    const v13, -0x830c47
""","""    const-string v0, "ring_start"

    const v13, -0xa93a06
"""))
ren(W+'State.smali',f'designFor(FFI){FL}',f'designForBase(FFI){FL}',f""".method designFor(FFI){FL}
    .locals 1

    invoke-static {{p0, p1, p2, p3}}, {T}designFor({S}FFI){FL}

    move-result-object v0

    return-object v0
.end method""")
# freeform layouts that remember they are Trio
p=W+'FreeLayout.smali'
def wrap(sig,new,call,args,mod=''):
    r=sig[sig.index(')')+1:]
    ren(p,mod+sig,mod+new+sig[sig.index('('):],f""".method {mod}{sig}
    .locals 1

    invoke-static {{{args}}}, {T}{call}

    move-result-object v0

    return-object v0
.end method""")
wrap('encode()Ljava/lang/String;','encodeBase',f'encode({FL})Ljava/lang/String;','p0')
wrap(f'copy(){FL}','copyBase',f'copy({FL}){FL}','p0')
wrap(f'reCanvas(FF){FL}','reCanvasBase',f'reCanvas({FL}FF){FL}','p0, p1, p2')
wrap(f'decode(Ljava/lang/String;){FL}','decodeBase',f'decode(Ljava/lang/String;){FL}','p0','static ')
wrap(f'fromGeometry({G}){FL}','fromGeometryBase',f'fromGeometry({G}){FL}','p0','static ')
def trio(sig,loc,body): return head(sig,loc,f"""    move-object/from16 v0, p0
    iget-boolean v0, v0, {FL}->trio:Z
    if-eqz v0, :trio_no
{body}""")
ed(p,trio(f'resolve(FFZ)[{RS}',15,f"""    move-object/from16 v0, p0
    move/from16 v1, p1
    move/from16 v2, p2
    invoke-static {{v0, v1, v2}}, {T}resolve({FL}FF)[{RS}
    move-result-object v0
    return-object v0"""),
 trio('arrange()V',13,f"""    invoke-static {{p0}}, {T}arrange({FL})V
    return-void"""),
 trio('add()Z',18,f"""    move-object/from16 v0, p0
    invoke-static {{v0}}, {T}add({FL})Z
    move-result v0
    return v0"""),
 trio('maxRadius()F',2,f"""    invoke-virtual {{p0}}, {FL}->shortSide()F
    move-result v0
    const/high16 v1, 0x3f000000
    mul-float/2addr v0, v1
    return v0"""),
 head('private valid(IFFFZ)Z',8,f"""    invoke-static {{p0}}, {T}loose({FL})Z
    move-result v0
    if-eqz v0, :trio_no
    invoke-static {{p0, p2, p3, p4}}, {T}fits({FL}FFF)Z
    move-result v0
    return v0"""))
s=open(p).read(); s=s.replace('# instance fields\n','# instance fields\n.field trio:Z\n\n',1); assert '.field trio:Z' in s; open(p,'w').write(s)
s=open(W+'DialGeometry.smali').read(); s=s.replace('# instance fields\n','# instance fields\n.field trio:I\n\n',1); assert '.field trio:I' in s; open(W+'DialGeometry.smali','w').write(s)
ed(W+'DialGeometry.smali',(f"""    .locals 0

    .line 26
    invoke-virtual {{p3, p1, p2, p4}}, {FL}->resolve(FFZ)[{RS}

    move-result-object p3

    invoke-direct {{p0, p1, p2, p3}}, {G}-><init>(FF[{RS})V
""",f"""    .locals 1

    .line 26
    invoke-virtual {{p3, p1, p2, p4}}, {FL}->resolve(FFZ)[{RS}

    move-result-object v0

    invoke-direct {{p0, p1, p2, v0}}, {G}-><init>(FF[{RS})V

    invoke-static {{p0, p3}}, {T}tag({G}{FL})V
"""),head('hasCarousel()Z',1,f"""    iget v0, p0, {G}->trio:I
    add-int/lit8 v0, v0, -0x2
    if-nez v0, :trio_no
    const/4 v0, 0x1
    return v0"""))
MA='Lcom/orbitcircles/widget/MotionArt;'
ed(W+'MotionArt.smali',(f"""    invoke-direct {{p1, v1, v2, v0}}, {G}-><init>(FF[{RS})V

    return-object p1
""",f"""    invoke-direct {{p1, v1, v2, v0}}, {G}-><init>(FF[{RS})V

    iget-object v0, p0, {MA}->expanded:{G}

    invoke-static {{p1, v0}}, {T}same({G}{G}){G}

    move-result-object p1

    return-object p1
"""),(f"""    invoke-direct {{v13, v8, v8, v2}}, {G}-><init>(FF[{RS})V
""",f"""    invoke-direct {{v13, v8, v8, v2}}, {G}-><init>(FF[{RS})V

    iget-object v2, v0, {MA}->expanded:{G}

    invoke-static {{v13, v2}}, {T}same({G}{G}){G}

    move-result-object v13
"""))
FD='Lcom/orbitcircles/widget/FreeLayoutDialog;'
ed(W+'FreeLayoutDialog.smali',(f"""    invoke-static {{}}, Lcom/orbitcircles/widget/FoldPolicy;->landscapeDesign(){FL}
""",f"""    iget-object v1, v0, {FD}->state:{S}

    const/4 v6, 0x2

    invoke-static {{v1, v6}}, {T}editorDefault({S}I){FL}
"""),(f"""    invoke-static {{v1, v6}}, Lcom/orbitcircles/widget/FoldPolicy;->defaultDesign(FF){FL}
""",f"""    iget-object v1, v0, {FD}->state:{S}

    const/4 v6, 0x1

    invoke-static {{v1, v6}}, {T}editorDefault({S}I){FL}
"""),('    const-string v5, "Circle size"\n\n    const/16 v6, 0x56\n','    const-string v5, "Circle size"\n\n    const/16 v6, 0x64\n'))
AD='Lcom/orbitcircles/widget/AppearanceDialog;'
s=open(W+'AppearanceDialog.smali').read(); a='.method private redraw()V\n    .locals 12\n'; assert s.count(a)==1
s=s.replace(a,a+f"""
    iget-object v0, p0, {AD}->activity:Landroid/app/Activity;

    invoke-static {{v0}}, {S}->read({C}){S}

    move-result-object v0

    iget-object v1, p0, {AD}->preview:Landroid/widget/ImageView;

    invoke-static {{v1, v0}}, {T}tidy(Landroid/view/View;{S})V
""")
a='    const/4 v4, 0x0\n\n    sget-object v5, Lcom/orbitcircles/widget/WidgetStyle;->FONT_NAMES'; assert s.count(a)==1; s=s.replace(a,a.replace('0x0','0x1'))
a='    const-string v3, "clock_format"\n'; assert s.count(a)==1; s=s.replace(a,a+'\n    const/4 v4, 0x0\n')
s=s.replace('"Show ZIP code"','"Show city or ZIP"'); open(W+'AppearanceDialog.smali','w').write(s)
def sub(f,a,b,n=1):
    s=open(W+f).read(); assert s.count(a)==n,(f,a,s.count(a)); open(W+f,'w').write(s.replace(a,b))
sub('LiveService.smali','const/high16 v4, 0x7f020000','const v4, 0x7f020003')
sub('ReleaseTools.smali','Version 3.0.4 RC5','Version 3.1.1'); sub('WeatherAlerts.smali','OrbitCircles/2.5 (personal Android widget)','OrbitCircles/3.1 (Android widget; bignazwow@gmail.com)')
sub('ReleaseTools.smali','to determine a ZIP or locality.','to determine a ZIP or locality, or a ZIP you typed to find its city name.',2)
sig=f'static paint({C}Landroid/graphics/Canvas;{G}{S}ZZ)V'
ed(W+'DialArt.smali',head(sig,33,f'''    move-object/from16 v0, p2
    invoke-static {{v0}}, {T}is({G})Z
    move-result v0
    if-eqz v0, :trio_no
    invoke-static/range {{p0 .. p5}}, {T}paint({C}Landroid/graphics/Canvas;{G}{S}ZZ)V
    return-void'''))
R='Landroid/widget/RemoteViews;'
ed(W+'OrbitWidget.smali',
 ('    aget v2, v2, v3\n\n    .line 105\n',f'    aget v2, v2, v3\n\n    invoke-static {{v7, v13, v2}}, {T}layout({G}{S}I)I\n\n    move-result v2\n\n    .line 105\n'),
 ('''    :goto_1d
    invoke-virtual {v11, v1, v0}, Landroid/widget/RemoteViews;->setContentDescription(ILjava/lang/CharSequence;)V
''',f'''    :goto_1d
    invoke-virtual {{v11, v1, v0}}, {R}->setContentDescription(ILjava/lang/CharSequence;)V

    move/from16 v0, p1

    invoke-static {{v6, v11, v7, v13, v0}}, {T}finish({C}{R}{G}{S}I)V
'''))
s=open(W+'AppearanceDialog.smali').read(); a='    const/4 v4, 0x0\n\n    sget-object v5, Lcom/orbitcircles/widget/WidgetStyle;->LAYOUT_NAMES'
assert s.count(a)==1; open(W+'AppearanceDialog.smali','w').write(s.replace(a,a.replace('0x0','0x4')))
ed(W+'WidgetStyle.smali',('''.method static constructor <clinit>()V
    .locals 4
''','''.method static constructor <clinit>()V
    .locals 5
'''),('    filled-new-array {v2, v3, v0, v1}, [Ljava/lang/String;','    const-string v4, "Trio dial (large clock in front)"\n\n    filled-new-array {v2, v3, v0, v1, v4}, [Ljava/lang/String;'))
ed(W+'LookProfiles.smali',('''    const-string v9, "dial_layout"

    invoke-interface {v0, v9, v8}, Ljava''','''    const/4 v9, 0x4

    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    const-string v9, "dial_layout"

    invoke-interface {v0, v9, v10}, Ljava'''),('''    const-string v9, "clock_font"

    invoke-interface {v0, v9, v8}''','''    const/4 v9, 0x1

    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    const-string v9, "clock_font"

    invoke-interface {v0, v9, v10}'''),('''    const-string v10, "ring_mode"

    invoke-interface {v0, v10, v8}''','''    const/4 v10, 0x1

    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    const-string v10, "ring_mode"

    invoke-interface {v0, v10, v11}'''),('''    const v10, -0x830c47

    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    const-string v11, "ring_start"''','''    const v10, -0xa93a06

    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    const-string v11, "ring_start"'''))
# manifest + version
m=open(A+'AndroidManifest.xml').read()
m=m.replace('package="com.orbitcircles.widget.preview"','package="com.orbitcircles.widget.trio"').replace('Orbit Circles 3.0.4 Preview','Orbit Circles').replace('android:icon="@drawable/ic_orbit"','android:icon="@drawable/ic_launcher"')
assert '@drawable/ic_launcher' in m
open(A+'AndroidManifest.xml','w').write(m)
y=open(A+'apktool.yml').read().replace('versionName: 3.0.4-rc5','versionName: 3.1.1').replace('versionCode: 21','versionCode: 23'); open(A+'apktool.yml','w').write(y)
# resources
os.makedirs(A+'res/font',exist_ok=True); pub=''
for n in ('light','medium','bold'): shutil.copy(os.path.join(ROOT,'fonts',f'Montserrat-{n.title()}.ttf'),A+f'res/font/montserrat_{n}.ttf')
shutil.copy(os.path.join(ROOT,'fonts','OFL.txt'),A+'assets/Montserrat-OFL.txt')
tap='    <FrameLayout android:layout_gravity="center|left|top" android:id="@id/%s" android:visibility="gone" android:layout_width="40.0dip" android:layout_height="40.0dip" />\n'
for w,wn in enumerate(('light','medium','bold')):
    for i,(n,src) in enumerate([('','orbit_widget'),('_12h','orbit_widget_12h'),('_24h','orbit_widget_24h')]):
        x=open(A+f'res/layout/{src}.xml').read()
        x=re.sub(r' android:shadow\w+="[^"]*"','',x)
        x=re.sub(r'(android:id="@id/time"[^>]*?)android:fontFamily="[^"]*"',rf'\1android:fontFamily="@font/montserrat_{wn}"',x)
        x=re.sub(r'(android:id="@id/date"[^>]*?)android:fontFamily="[^"]*"',r'\1android:fontFamily="@font/montserrat_medium"',x)
        x=re.sub(r'(android:id="@id/date"[^>]*?)android:format12Hour="[^"]*" android:format24Hour="[^"]*"',r'\1android:maxLines="1" android:textAllCaps="true" android:format12Hour="@string/trio_date" android:format24Hour="@string/trio_date"',x)
        k=x.index('    <FrameLayout android:layout_gravity="center|left|top" android:id="@id/battery_prev"'); x=x[:k]+tap%'trio_pin'+tap%'trio_look'+x[k:]
        assert x.count('@string/trio_date')==2 and x.count('@font/')==2
        nm=f'trio_{wn}{n}'; open(A+f'res/layout/{nm}.xml','w').write(x); pub+=f'    <public type="layout" name="{nm}" id="0x7f0400{0x32+w*3+i:02x}" />\n'
for i,n in enumerate(('light','medium','bold')): pub+=f'    <public type="font" name="montserrat_{n}" id="0x7f08000{i}" />\n'
pub+='    <public type="id" name="trio_pin" id="0x7f030023" />\n    <public type="id" name="trio_look" id="0x7f030024" />\n'
for i,n in enumerate(('ic_launcher','ic_stat','ic_launcher_fg','ic_launcher_mono')): pub+=f'    <public type="drawable" name="{n}" id="0x7f02000{i+2}" />\n'
idp=A+'res/values/ids.xml'
if os.path.exists(idp): q=open(idp).read(); open(idp,'w').write(q.replace('</resources>','    <item type="id" name="trio_pin" />\n    <item type="id" name="trio_look" />\n</resources>'))
else: open(idp,'w').write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <item type="id" name="trio_pin" />\n    <item type="id" name="trio_look" />\n</resources>\n')
def circ(x,y,r): return f'M{x-r},{y} A{r},{r} 0,1 1,{x+r} {y} A{r},{r} 0,1 1,{x-r} {y} Z'
V='<?xml version="1.0" encoding="utf-8"?>\n<vector android:height="%gdip" android:width="%gdip" android:viewportWidth="%g" android:viewportHeight="%g"\n  xmlns:android="http://schemas.android.com/apk/res/android">\n%s</vector>\n'
P='    <path android:pathData="%s" android:fillColor="%s" android:strokeColor="%s" android:strokeWidth="%g" android:strokeLineCap="round" />\n'
fg=P%(circ(35,55,11.5),'#ff344c63','#ff9bbdd3',2)+P%(circ(73,55,11.5),'#ff344c63','#ff9bbdd3',2)+P%(circ(54,54,18),'#ff223a50','#ff223a50',3.5)+P%(circ(54,54,18),'#00000000','#ff4a6680',3)+P%('M47.84,70.91 A18,18 0,1 1,71.61 50.26','#00000000','#ff55e3be',3.4)+P%('M54,43.5 L54,54 L61.5,58','#00000000','#fff7fbff',2.8)
mono=P%('M41.5,45.5 A11.5,11.5 0,1 0,41.5 64.5','#00000000','#ffffffff',2.8)+P%('M66.5,45.5 A11.5,11.5 0,1 1,66.5 64.5','#00000000','#ffffffff',2.8)+P%(circ(54,54,17),'#00000000','#ffffffff',3.2)+P%('M54,44 L54,54 L61,58','#00000000','#ffffffff',2.8)
import re as _r
def butt(x): return _r.sub(r'(pathData="M(?:41.5,45.5|66.5,45.5|7.3,9|16.7,9) [^>]*strokeLineCap=")round',r'\1butt',x)
mono=butt(mono)
R=A+'res/drawable/'
open(R+'ic_launcher_fg.xml','w').write(V%(108,108,108,108,fg)); open(R+'ic_launcher_mono.xml','w').write(V%(108,108,108,108,mono))
stat=P%('M7.3,9 A3.8,3.8 0,1 0,7.3 15.4','#00000000','#ffffffff',1.5)+P%('M16.7,9 A3.8,3.8 0,1 1,16.7 15.4','#00000000','#ffffffff',1.5)+P%(circ(12,12,6.2),'#00000000','#ffffffff',1.7)+P%('M12,8.8 L12,12 L14.3,13.4','#00000000','#ffffffff',1.5)
open(R+'ic_stat.xml','w').write(V%(24,24,24,24,butt(stat)))
open(A+'res/values/colors.xml','a').close(); os.remove(A+'res/values/colors.xml')
open(R+'ic_launcher.xml','w').write('<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n    <background><color android:color="#ff14263a" /></background>\n    <foreground android:drawable="@drawable/ic_launcher_fg" />\n    <monochrome android:drawable="@drawable/ic_launcher_mono" />\n</adaptive-icon>\n')
p=A+'res/values/public.xml'; s=open(p).read(); open(p,'w').write(s.replace('</resources>',pub+'</resources>'))
p=A+'res/values/strings.xml'; s=open(p).read(); open(p,'w').write(s.replace('</resources>','    <string name="trio_date">EEE\\u2002<big><big>d</big></big>\\u2002MMM</string>\n</resources>'))
shutil.copy(os.path.join(ROOT,'patch','widget_preview.png'),A+'res/drawable-nodpi/widget_preview.png')

p=A+'res/xml/orbit_widget.xml'; s=open(p).read()
s=s.replace('android:minHeight="190.0dip"','android:minHeight="110.0dip"').replace('android:minResizeHeight="165.0dip"','android:minResizeHeight="110.0dip"').replace('android:targetCellHeight="3"','android:targetCellHeight="2"'); assert '110.0dip' in s; open(p,'w').write(s)
