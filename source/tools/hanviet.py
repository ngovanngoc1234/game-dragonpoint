import re,sys,os
HV=dict(zip(list('一专中之仗仙低体作佣侍元光全兵兽冰凯击刚初制剂剑力加动匕化半卫命器回土圣地埃堕填增复大妖姬宝小尘布帆带幸弓强影御微心念怒恢意愤戒战打技指掣攻效斑斗旧晶暗暴服木末术杂杖杨构果柚柳桃梨槐檀此武母水法注洁浮海深源火灵灼热焰然物猫玉珠理琉璃生甲白的皮目盾眼短石矿砂礼祖神粉粒精素紫红级纯线结绿翅耀者耐能腐腰腾自色花药落蓝薄蚀血袍被谱质身运迷通速造避重量金钻铁铜铠银链锐锤长闪防附雾霜青项首骨高鬼魂魔鸡黄黑龙'),
'nhất chuyên trung chi trượng tiên đê thể tác dong thị nguyên quang toàn binh thú băng khải kích cương sơ chế tễ kiếm lực gia động chủy hóa bán vệ mệnh khí hồi thổ thánh địa ai đọa điền tăng phục đại yêu cơ bảo tiểu trần bố phàm đái hạnh cung cường ảnh ngự vi tâm niệm nộ khôi ý phẫn giới chiến đả kỹ chỉ xế công hiệu ban đấu cựu tinh ám bạo phục mộc mạt thuật tạp trượng dương cấu quả du liễu đào lê hòe đàn thử vũ mẫu thủy pháp chú khiết phù hải thâm nguyên hỏa linh chước nhiệt diễm nhiên vật miêu ngọc châu lý lưu ly sinh giáp bạch đích bì mục thuẫn nhãn đoản thạch khoáng sa lễ tổ thần phấn lạp tinh tố tử hồng cấp thuần tuyến kết lục sí diệu giả nại năng hủ yêu đằng tự sắc hoa dược lạc lam bạc thực huyết bào bị phổ chất thân vận mê thông tốc tạo tị trọng lượng kim toản thiết đồng khải ngân liên duệ chùy trường thiểm phòng phụ vụ sương thanh hạng thủ cốt cao quỷ hồn ma kê hoàng hắc long'.split()))
# tu ghep co nghia quen thuoc (uu tien truoc khi phien am tung chu)
WORDS={'初级':'Sơ Cấp','中级':'Trung Cấp','高级':'Cao Cấp','制造':'Chế Tạo','制作':'Chế Tác','矿石':'Khoáng Thạch','砂尘':'Sa Trần','砂粒':'Sa Lạp',
'微粒':'Vi Lạp','粉末':'Phấn Mạt','晶体':'Tinh Thể','构造体':'Cấu Tạo Thể','结晶':'Kết Tinh','光谱':'Quang Phổ','尘埃':'Trần Ai','浮尘':'Phù Trần',
'灵魂线':'Linh Hồn Tuyến','药剂':'Dược Tễ','药水':'Dược Thủy','长袍':'Trường Bào','铠甲':'Khải Giáp','项链':'Hạng Liên','戒指':'Giới Chỉ','腰带':'Yêu Đái',
'匕首':'Chủy Thủ','短杖':'Đoản Trượng','短剑':'Đoản Kiếm','短弓':'Đoản Cung','短锤':'Đoản Chùy','小锤':'Tiểu Chùy','皮甲':'Bì Giáp','重甲':'Trọng Giáp',
'宝石':'Bảo Thạch','红宝石':'Hồng Bảo Thạch','蓝宝石':'Lam Bảo Thạch','祖母绿':'Lục Bảo','紫水晶':'Tử Thủy Tinh','钻石':'Kim Cương','金猫眼':'Kim Miêu Nhãn',
'海之心':'Hải Chi Tâm','的效果':' - Hiệu Quả','攻速':'Tốc Đánh','物理暴击':'Bạo Kích Vật Lý','魔法暴击':'Bạo Kích Ma Pháp'}
LAT={'bao thach':'Bảo Thạch'}
def cap(w): return w[:1].upper()+w[1:]
def translit(s):
    out=[]; i=0
    s2=s
    for k,v in LAT.items(): s2=s2.replace(k,'\x00'+v+'\x00')
    parts=re.split('\x00',s2)
    res=[]
    for part in parts:
        if not re.search(r'[一-鿿]',part): 
            if part.strip(): res.append(part.strip())
            continue
        i=0
        while i<len(part):
            m=None
            for L in range(5,1,-1):
                if part[i:i+L] in WORDS: m=part[i:i+L]; break
            if m: res.append(WORDS[m]); i+=len(m); continue
            c=part[i]
            if c in HV: res.append(cap(HV[c]))
            elif c.strip(): res.append(c)
            i+=1
    return ' '.join(x for x in res if x).replace('  ',' ').replace(' - ',' - ').strip()
if __name__=='__main__':
    res=sys.argv[1]; spec={'data/gather/souls/souls.xml':['name'],'data/gather/gather.xml':['name'],'data/manuf/blacksmith/blacksmith.xml':['name'],
     'data/manuf/gather/gather.xml':['name'],'data/manuf/craftsman/craftsman.xml':['name'],'data/manuf/jeweler/jeweler.xml':['name'],
     'data/manuf/dispenser/dispenser.xml':['name'],'data/skill/unit/property/change_property.xml':['name'],'data/skill/unit/enhance/enhance_skill.xml':['name']}
    DES={'一种大地元素的尘埃':'Một loại bụi nguyên tố đại địa','世界中所有物质的基本架构':'Cấu trúc cơ bản của mọi vật chất trên thế gian',
     '元素的浮尘，富有强烈的魔力':'Bụi nguyên tố, chứa ma lực mạnh mẽ','宝石的砂砾，很贵重的东西':'Cát sỏi bảo thạch, vô cùng quý giá',
     '木头的微粒，比砂尘颗粒更大':'Vi hạt gỗ, to hơn hạt cát bụi','水雾状的东西，有特殊价值':'Thứ như sương nước, có giá trị đặc biệt',
     '混合物质的砂尘，比尘埃更大个':'Cát bụi vật chất hỗn hợp, to hơn bụi thường','珍珠的粉末，非常稀有':'Bột trân châu, cực kỳ hiếm',
     '阳光的射线，是世界构成的一部分':'Tia nắng mặt trời, một phần cấu thành thế giới'}
    n=0
    for f,tags in spec.items():
        p=os.path.join(res,f); raw=open(p,'rb').read(); bom=raw.startswith(b'\xef\xbb\xbf'); t=raw.decode('utf-8-sig')
        def rep(m):
            global n
            tg,s=m.group(1),m.group(2).strip()
            if not re.search(r'[一-鿿]',s) or s=='被动0级技能全填此ID': return m.group(0)
            n+=1; return '<%s>%s</%s>'%(tg,DES.get(s) or translit(s),tg)
        t=re.sub(r'<(name|des)>([^<]*)</(?:name|des)>',rep,t)
        open(p,'wb').write((b'\xef\xbb\xbf' if bom else b'')+t.encode('utf8'))
    print('translated',n)
    for s in ['初级青铜短杖制造','土灵魂晶体制作','高级强力恢复药剂制造','冰霜法术专精的效果','初级物理暴击bao thach制造','紫色迷雾结晶']: print(s,'->',translit(s))
