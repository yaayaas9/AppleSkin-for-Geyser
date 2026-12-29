import json,os,re,zipfile
from PIL import Image
R='/home/claude/as/'; P=R+'pack/'; V=R+'vs/resource_pack/'
for d in ('ui/appleskin','textures/appleskin','texts'): os.makedirs(P+d,exist_ok=True)
def w(p,o): open(P+p,'w',encoding='utf-8').write(json.dumps(o,indent=1,ensure_ascii=False))
VER=[1,2,0]
w('manifest.json',{"format_version":2,"header":{"name":"AppleSkin for Geyser","description":"Made by Yousef. Shows saturation, exhaustion and food values. Needs the matching server mod. Based on AppleSkin by squeek502.",
 "uuid":"6b0f4c52-3d5e-4c0b-9a7f-2f1f7a5be9d4","version":VER,"min_engine_version":[1,21,0]},
 "modules":[{"type":"resources","uuid":"c3a1d6fe-7f42-4b4e-8f0d-51be0c9c27ab","version":VER}]})
# textures
ic=Image.open(R+'apsk/resources/assets/appleskin/textures/icons.png').convert('RGBA')
for l in range(4): ic.crop((9*l,0,9*l+9,9)).save(P+f'textures/appleskin/saturation_{l}.png')
ic.crop((0,18,81,27)).save(P+'textures/appleskin/exhaustion.png')
I=Image.new('RGBA',(18,18),(0,0,0,0)); f=Image.open(V+'textures/ui/hunger_background.png').convert('RGBA'); g=Image.open(V+'textures/ui/hunger_full.png').convert('RGBA')
I=Image.new('RGBA',(9,9),(58,92,44,255)); I.alpha_composite(f); I.alpha_composite(g); I.alpha_composite(ic.crop((27,0,36,9)))
c=Image.new('RGBA',(128,128),(58,92,44,255)); c.paste(I.resize((108,108),0),(10,10)); c.save(P+'pack_icon.png')
# ui
def has(tok): return [{"binding_type":"view","source_control_name":"appleskin_data","resolve_sibling_scope":True,
  "source_property_name":"(not ((#preserved_text - $token) = #preserved_text))","target_property_name":"#visible"}]
ui={"namespace":"appleskin",
 "flash_in":{"anim_type":"alpha","easing":"linear","duration":0.4,"from":0.0,"to":0.65,"next":"@appleskin.flash_hold"},
 "flash_hold":{"anim_type":"wait","duration":0.4,"next":"@appleskin.flash_out"},
 "flash_out":{"anim_type":"alpha","easing":"linear","duration":0.4,"from":0.65,"to":0.0,"next":"@appleskin.flash_rest"},
 "flash_rest":{"anim_type":"wait","duration":0.4,"next":"@appleskin.flash_in"},
 "data":{"type":"panel","size":[0,0],"bindings":[
  {"binding_name":"#tip_text","binding_condition":"always"},
  {"binding_name":"#tip_text","binding_name_override":"#preserved_text","binding_condition":"visibility_changed"},
  {"binding_type":"view","source_property_name":"(not (#tip_text = #preserved_text) and not ((#tip_text - $update_string) = #tip_text))","target_property_name":"#visible"}]},
 "icon":{"type":"image","size":[9,9],"anchor_from":"top_left","anchor_to":"top_left","layer":3,"bindings":has(0)},
 "icon_flash@appleskin.icon":{"alpha":"@appleskin.flash_in","layer":4}}
ctl=[{"appleskin_data@appleskin.data":{}}]
for n in range(1,28): # one picture per step of 3 pixels, growing from the right
    ctl.append({f"e{n:02d}@appleskin.icon":{"$token":f"ue{n:02d}","texture":"textures/appleskin/exhaustion","size":[3*n,9],"uv":[81-3*n,0],"uv_size":[3*n,9],"offset":[81-3*n,0],"alpha":0.75,"layer":0}})
def add(kind,i,l,base,tex,layer=None):
    t=f"{kind}{chr(65+i)}{l}"; d={"$token":"u"+t,"texture":tex,"offset":[72-8*i,0]}
    if layer: d["layer"]=layer
    ctl.append({f"{t}@appleskin.{base}":d})
for i in range(10):
    for l in range(4): add('s',i,l,'icon',f'textures/appleskin/saturation_{l}')
    for l in range(4): add('p',i,l,'icon_flash',f'textures/appleskin/saturation_{l}',5)
    for l,n in enumerate(('half','full')):
        add('f',i,l,'icon_flash',f'textures/ui/hunger_{n}',2); add('r',i,l,'icon_flash',f'textures/ui/hunger_effect_{n}',2)
ui["bar"]={"type":"panel","size":[81,9],"$update_string":"geyseropt:cooldown:","bindings":[{"binding_name":"#show_survival_ui","binding_name_override":"#visible"}],"controls":ctl}
w('ui/appleskin/ui.json',ui); w('ui/_ui_defs.json',{"ui_defs":["ui/appleskin/ui.json"]})
def ins(off,a): return {"modifications":[{"array_name":"controls","operation":"insert_back","value":[{"appleskin_bar@appleskin.bar":{"offset":off,"anchor_from":a,"anchor_to":a}}]}]}
w('ui/hud_screen.json',{"namespace":"hud","centered_gui_elements_at_bottom_middle":ins([100,-32],"bottom_left"),
 "centered_gui_elements_at_bottom_middle_touch":ins([120,-32],"bottom_left"),"not_centered_gui_elements":ins([-2,2],"top_right")})
# small tooltip icons, on an unused font page. On a 256x256 page 1 image pixel = 1 GUI pixel, and row 4 of a cell
# lines up with the top of capital letters
os.makedirs(P+'font',exist_ok=True); G=Image.new('RGBA',(256,256),(0,0,0,0))
def cell(i,im): G.paste(im,(16*i,16+4))
BOX=(0,0,8,8)
for i,n in enumerate(('hunger_half','hunger_full','hunger_effect_half','hunger_effect_full')):
    a=Image.open(V+f'textures/ui/{n}.png').convert('RGBA'); b=a.getchannel('A').getbbox(); f=Image.open(V+'textures/ui/hunger_full.png').convert('RGBA').getchannel('A').getbbox()
    x,y=f[0],f[1]; assert f[2]-x<=8 and f[3]-y<=8,f
    cell(i,a.crop((x,y,x+8,y+8)))
for l in range(4): cell(4+l,ic.crop((7*l,27,7*l+7,34)))
G.save(P+'font/glyph_E7.png')
g=lambda i:chr(0xE710+i)
import math
HARM={'pufferfish','chicken','rotten_flesh','spider_eye','poisonous_potato'}
def icons(n,h,s):
    o=2 if n in HARM else 0
    a=(g(o) if h%2 else '')+g(o+1)*(h//2)
    b=''
    for i in reversed(range(math.ceil(s/2))):
        p=s/2-i; b+=g(4+(3 if p>=1 else 2 if p>.5 else 1 if p>.25 else 0))
    return a,b
# food values in names
key={'cod':'fish','cooked_cod':'cooked_fish','tropical_fish':'clownfish','enchanted_golden_apple':'appleEnchanted','cooked_mutton':'muttonCooked','mutton':'muttonRaw','cooked_porkchop':'porkchop_cooked','melon_slice':'melon'}
foods=[]; CRAFT={'bread','cookie','golden_apple','golden_carrot','pumpkin_pie','dried_kelp','honey_bottle','mushroom_stew','beetroot_soup','rabbit_stew','suspicious_stew'}
for L in open(R+'foods.txt'):
    _,n,h,s,_=L.split()
    if not n.endswith('_bucket'): foods.append((f"item.{key.get(n,n)}.name",)+(n in CRAFT,)+icons(n,int(h),round(float(s),3)))
langs=json.load(open(V+'texts/languages.json')); w('texts/languages.json',langs); miss=[]
for l in langs:
    d={}
    for L in open(V+f'texts/{l}.lang',encoding='utf-8-sig'):
        if '=' in L and not L.startswith('#'):
            k,v=L.rstrip('\n').split('=',1); d[k.strip()]=re.split(r'\t+#|\t',v)[0].strip()
    out=[]
    for k,one,h,s in foods:
        if not one: continue
        if k not in d: miss.append((l,k)); continue
        out.append(f"{k}={d[k]}{chr(92)+'n'}§r§f{h}{chr(92)+'n'}{s}")
    open(P+f'texts/{l}.lang','w',encoding='utf-8').write('\n'.join(out)+'\n')
print(len(foods),'foods',len(langs),'languages missing',miss)
z=zipfile.ZipFile(R+'AppleSkin_for_Geyser.mcpack','w',zipfile.ZIP_DEFLATED)
for a,_,fs in os.walk(P):
    for f in sorted(fs): z.write(os.path.join(a,f),os.path.relpath(os.path.join(a,f),P))
z.close()
