import re,sys,os
res=sys.argv[1]
STAT={'力量':'Sức Mạnh','命中':'Chính Xác','幸运':'May Mắn','所有抗性':'Mọi Kháng Tính','敏捷':'Nhanh Nhẹn','智力':'Trí Lực','物理暴击':'Bạo Kích Vật Lý',
'精神':'Tinh Thần','耐力':'Thể Lực','闪避':'Né Tránh','防御':'Phòng Ngự','魔法值':'Ma Pháp','魔法暴击':'Bạo Kích Ma Pháp'}
EL={'冰':'Băng','火':'Hỏa','暗影':'Ám Ảnh','自然':'Tự Nhiên','神圣':'Thần Thánh'}
PASS={'魔法暴击等级':'cấp Bạo Kích Ma Pháp','幸运':'May Mắn','物理伤害值':'sát thương vật lý','精神':'Tinh Thần','冰魔法伤害':'sát thương ma pháp Băng',
'力量':'Sức Mạnh','攻击速度':'tốc độ tấn công','敏捷':'Nhanh Nhẹn','智力':'Trí Lực','物理暴击':'Bạo Kích Vật Lý','命中等级等级':'cấp Chính Xác',
'火魔法伤害值':'sát thương ma pháp Hỏa','物理攻击速度':'tốc độ tấn công vật lý','魔法值上限':'giới hạn Ma Pháp'}
PET_NAMES=dict(zip('冰雾 冰霜震击 功夫 吐息 圣洁之光 圣纹 天启 天赐之力 天运 如意剑术 寒冰之刺 寒冰凝聚 尖啸 巨力 巨蹄践踏 开智 当康之力 当康之咬 当康冲击 当康智慧 悦动之鸣 撕裂之咬 断筋之咬 梦魇 清醒 灵动 灵性 灵纹 炽焰 烈焰之吻 烈焰冲撞 烈焰喷射 热舞 猛虎击 碎裂 精准利爪 能源 舞剑术 落叶剑术 虎啸 虎威 裂变 裂纹 角刺 诸怀之怒 诸怀之狂 诸怀怒击 诸怀撕裂 轻舞 醉剑术 重击 长鸣 颤抖 驭法之术 麟纹 龙运'.split(),
['Băng Vụ','Băng Sương Chấn Kích','Công Phu','Thổ Tức','Thánh Khiết Chi Quang','Thánh Văn','Thiên Khải','Thiên Tứ Chi Lực','Thiên Vận','Như Ý Kiếm Thuật',
'Hàn Băng Chi Thứ','Hàn Băng Ngưng Tụ','Tiêm Khiếu','Cự Lực','Cự Đề Tiễn Đạp','Khai Trí','Đương Khang Chi Lực','Đương Khang Chi Giảo','Đương Khang Xung Kích',
'Đương Khang Trí Tuệ','Duyệt Động Chi Minh','Tê Liệt Chi Giảo','Đoạn Cân Chi Giảo','Mộng Yểm','Thanh Tỉnh','Linh Động','Linh Tính','Linh Văn','Sí Diễm',
'Liệt Diễm Chi Vẫn','Liệt Diễm Xung Chàng','Liệt Diễm Phún Xạ','Nhiệt Vũ','Mãnh Hổ Kích','Toái Liệt','Tinh Chuẩn Lợi Trảo','Năng Nguyên','Vũ Kiếm Thuật',
'Lạc Diệp Kiếm Thuật','Hổ Khiếu','Hổ Uy','Liệt Biến','Liệt Văn','Giác Thứ','Chư Hoài Chi Nộ','Chư Hoài Chi Cuồng','Chư Hoài Nộ Kích','Chư Hoài Tê Liệt',
'Khinh Vũ','Túy Kiếm Thuật','Trọng Kích','Trường Minh','Chiến Lật','Ngự Pháp Chi Thuật','Lân Văn','Long Vận']))
N=r'(\d+)'
RULES=[
 (r'技能等级N，使用延迟N秒，攻击距离N，消耗N点魔法值，使目标受到普通攻击伤害附加N点额外伤害。','Kỹ năng cấp {0}, hồi chiêu {1} giây, tầm đánh {2}, tiêu hao {3} ma pháp, gây sát thương đánh thường cộng thêm {4} sát thương.'),
 (r'技能等级N，使用延迟N秒，攻击距离N，消耗N点魔法值，使目标受到N倍普通攻击伤害附加N点额外伤害。','Kỹ năng cấp {0}, hồi chiêu {1} giây, tầm đánh {2}, tiêu hao {3} ma pháp, gây {4} lần sát thương đánh thường cộng thêm {5} sát thương.'),
 (r'技能等级N，使用延迟N秒，消耗N点魔法值，恢复主人N点生命值。','Kỹ năng cấp {0}, hồi chiêu {1} giây, tiêu hao {2} ma pháp, hồi {3} sinh lực cho chủ nhân.'),
 (r'技能等级N，使用延迟N秒，消耗N点魔法值，恢复主人N点魔法值。','Kỹ năng cấp {0}, hồi chiêu {1} giây, tiêu hao {2} ma pháp, hồi {3} ma pháp cho chủ nhân.'),
 (r'技能等级N，使用延迟N秒，攻击距离N，消耗N点魔法值，使目标受到N点(冰|火|暗影|自然|神圣)伤害。','Kỹ năng cấp {0}, hồi chiêu {1} giây, tầm đánh {2}, tiêu hao {3} ma pháp, gây {4} sát thương {E}.'),
 (r'技能等级N，使用延迟N秒，消耗N点魔法值，以自己为中心半径N的范围内所有敌方成员受到N点(冰|火|暗影|自然|神圣)伤害。','Kỹ năng cấp {0}, hồi chiêu {1} giây, tiêu hao {2} ma pháp, mọi kẻ địch trong bán kính {3} quanh bản thân chịu {4} sát thương {E}.'),
 (r'技能等级N，使用延迟N秒，消耗N点魔法值，对以自己为中心半径N的范围内所有敌方成员造成N点(冰|火|暗影|自然|神圣)伤害。','Kỹ năng cấp {0}, hồi chiêu {1} giây, tiêu hao {2} ma pháp, gây {4} sát thương {E} cho mọi kẻ địch trong bán kính {3} quanh bản thân.'),
 (r'技能等级N，使用延迟N秒，消耗N点魔法值，使自己前方N\*N的?范围内所有敌方成员受到N点(冰|火|暗影|自然|神圣)伤害。','Kỹ năng cấp {0}, hồi chiêu {1} giây, tiêu hao {2} ma pháp, mọi kẻ địch trong vùng {3}x{4} phía trước chịu {5} sát thương {E}.'),
 (r'技能等级N，被动技能，(\S+?)提升N%。','Kỹ năng cấp {0}, bị động, tăng {P} thêm {1}%.'),
]
COMPILED=[(re.compile('^'+p.replace('N',N)+'$'),o) for p,o in RULES]
def tr_desc(s):
    for rx,o in COMPILED:
        m=rx.match(s)
        if not m: continue
        g=list(m.groups()); nums=[x for x in g if x.isdigit()]; words=[x for x in g if not x.isdigit()]
        E=EL.get(words[0],words[0]) if words and words[0] in EL else ''
        P=PASS.get(words[0],None) if words else None
        if '{P}' in o and P is None: return None
        return o.format(*nums,E=E,P=P or '')
    return None
def tr_suite(s):
    out=s
    for k in sorted(STAT,key=len,reverse=True): out=out.replace(k,STAT[k])
    return None if re.search(r'[一-鿿]',out) else out
def process(f,tag,fn):
    p=os.path.join(res,f); raw=open(p,'rb').read(); bom=raw.startswith(b'\xef\xbb\xbf'); t=raw.decode('utf-8-sig'); c=[0,0]
    def rep(m):
        s=m.group(1).strip()
        if not re.search(r'[一-鿿]',s): return m.group(0)
        v=fn(s)
        if v is None: c[1]+=1; return m.group(0)
        c[0]+=1; return '<%s>%s</%s>'%(tag,v,tag)
    t=re.sub(r'<%s>([^<]*)</%s>'%(tag,tag),rep,t)
    open(p,'wb').write((b'\xef\xbb\xbf' if bom else b'')+t.encode('utf8')); print(f,tag,'ok',c[0],'left',c[1])
process('data/skill/pet/skill/pet_skill.xml','description',tr_desc)
process('data/skill/pet/skill/pet_skill.xml','name',lambda s:PET_NAMES.get(s))
process('data/goods/armor/suite/suite.xml','description',tr_suite)
