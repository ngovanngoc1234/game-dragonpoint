import os,re,sys,json
T = {
'活动说明':'Hướng Dẫn Sự Kiện','更改键位':'Đổi Phím','恢复默认':'Khôi Phục Mặc Định','是否恢复成系统默认键位？':'Khôi phục phím về mặc định của hệ thống?',
'是否要与':'Bạn có muốn cùng ','脱离师徒关系？':' cắt đứt quan hệ sư đồ?','添加昵称':'Thêm Biệt Danh','宠物属性':'Thuộc Tính Trân Thú',
'宠物物品':'Vật Phẩm Trân Thú','宠物技能':'Kỹ Năng Trân Thú','修改名字':'Đổi Tên','放生宠物':'Phóng Sinh Trân Thú','确定放生 ':'Xác nhận phóng sinh ',
'物品贩卖':'Bán Vật Phẩm','贩卖设置':'Cài Đặt Bán','槽进化点':'Điểm Tiến Hóa','进\\t\\t  化':'Tiến\\t\\t  Hóa',
'帽顶':'Đỉnh Mũ','帽檐':'Vành Mũ','质地':'Chất Liệu','衣衬':'Lót Áo','衣袖':'Tay Áo','护掌':'Hộ Chưởng','护指':'Hộ Chỉ','靴面':'Mặt Giày',
'靴跟':'Gót Giày','项圈':'Vòng Cổ','挂坠':'Mặt Dây','指圈':'Vòng Nhẫn','宝石':'Bảo Thạch','手圈':'Vòng Tay','雕纹':'Hoa Văn',
'矛身':'Thân Mâu','矛柄':'Cán Mâu','矛刃':'Lưỡi Mâu','矛缨':'Tua Mâu','锤身':'Thân Chùy','锤柄':'Cán Chùy','锤头':'Đầu Chùy','沉铁':'Sắt Nặng',
'杖身':'Thân Trượng','手柄':'Tay Cầm','弓身':'Thân Cung','弓弦':'Dây Cung','箭刃':'Mũi Tên','箭羽':'Lông Tên','剑身':'Thân Kiếm',
'剑柄':'Chuôi Kiếm','剑刃':'Lưỡi Kiếm','剑气':'Kiếm Khí','纸张':'Giấy','木轴':'Trục Gỗ','墨迹':'Vết Mực','咒文':'Chú Văn',
' 物理攻击力':' Lực Công Vật Lý','切磋PK':'Tỷ Thí PK','装备细化':'Tinh Luyện Trang Bị','系统消息':'Tin Hệ Thống','需要材料':'Nguyên Liệu Cần',
'友':'Bạn','会':'Hội','系':'Hệ','陌':'Lạ','\\nHTTP连接\\n':'\\nKết nối HTTP\\n','\\nSOCKET 连接\\n':'\\nKết nối SOCKET\\n','排行榜':'Bảng Xếp Hạng',
'连接方式:':'Kiểu kết nối:','HTTP连接\\n':'Kết nối HTTP\\n','发送次数:':'Số lần gửi:','平均延迟:':'Độ trễ TB:','丢包次数:':'Số gói mất:','次':' lần',
'您是否修复游戏并退出游戏？':'Bạn có muốn sửa lỗi game và thoát game?','兵器谱':'Binh Khí Phổ','转让帮派':'Chuyển Nhượng Bang',
'搜索':'Tìm Kiếm','生活':'Sinh Hoạt','邮箱服务':'Hộp Thư','兽栏扩容':'Mở Rộng Chuồng Thú','返':'Về','返回':'Quay Lại','件':' cái',
'Error! 获取装备绑定系数时，角色类型错误!':'Lỗi! Sai loại nhân vật khi lấy hệ số khóa trang bị!',
'Error! 获取默认装备时，玩家的职业类型错误！':'Lỗi! Sai nghề nghiệp khi lấy trang bị mặc định!',
'Error! 资源池尚未初始化!':'Lỗi! Kho tài nguyên chưa khởi tạo!','Error! 不存在!':'Lỗi! Không tồn tại!',
'已停止写进Log,按 0 键切换':'Đã dừng ghi Log, bấm phím 0 để bật/tắt',
'Exception: saveResRecordStore: 添加资源本身异常，strRsPath':'Exception: saveResRecordStore: lỗi thêm tài nguyên, strRsPath',
'Exception: 打开记录集异常: strRsPath':'Exception: lỗi mở RMS: strRsPath',
'Exception: 打开RMS异常，在捕获后关闭时又异常: strRsPath':'Exception: lỗi mở/đóng RMS: strRsPath',
'Error! 解析资源路径，获取资源目录出错！':'Lỗi! Phân tích đường dẫn tài nguyên thất bại!',
'Exception: saveResRecordStore: 添加资源索引时异常，strRsPath':'Exception: saveResRecordStore: lỗi thêm chỉ mục, strRsPath',
'Exception: 打开记录集异常: rmDirName:':'Exception: lỗi mở RMS: rmDirName:',
'Exception: 打开RMS异常，在捕获后关闭时又异常: rmDirName:':'Exception: lỗi mở/đóng RMS: rmDirName:',
'Exception: 从rms中提取数据时异常，将资源索引重载至内存':'Exception: lỗi đọc RMS, nạp lại chỉ mục vào bộ nhớ',
'Exception: 打开RMS异常或数据错误: strRsPath':'Exception: lỗi mở RMS hoặc dữ liệu hỏng: strRsPath',
'Exception: cleanRMSRecord 打开记录集异常: rmDirName:':'Exception: cleanRMSRecord lỗi mở RMS: rmDirName:',
'Exception: cleanRMSRecord 打开RMS异常，在捕获后关闭时又异常: rmDirName:':'Exception: cleanRMSRecord lỗi mở/đóng RMS: rmDirName:',
'Warning!: 获取资源索引时, 返回为空，rmDirName： ':'Cảnh báo: chỉ mục tài nguyên rỗng, rmDirName: ',
'Exception: initRMList: 获取资源索引时异常，rmDirName':'Exception: initRMList: lỗi lấy chỉ mục, rmDirName',
'Exception: 打开RMS或关闭或读取数据时异常，在捕获后关闭时又异常: rmDirName':'Exception: lỗi mở/đọc/đóng RMS: rmDirName',
'本地RMS有记录，存储位置：':'RMS có bản ghi, vị trí: ','本地RMS无记录,存储位置：':'RMS không có bản ghi, vị trí: ','服务器，':'máy chủ, ',
'，记录至RMS，':', lưu vào RMS, ','本地读取失败，无需记录至RMS，':'Đọc cục bộ thất bại, không lưu RMS, ','没找到rms serviseID':'Không tìm thấy serviceID trong RMS',
'发送短信失败!':'Gửi tin nhắn thất bại!','发送短信成功!':'Gửi tin nhắn thành công!','发送短信异常!':'Lỗi gửi tin nhắn!','异常:':'Lỗi:',
'发SMS sendTextMessage':'Gửi SMS sendTextMessage','提示':'Thông Báo',
'Error!!! 该npc任务哈希表中不存在该组数据!':'Lỗi! Không có dữ liệu nhóm này trong bảng nhiệm vụ NPC!',
'Error!!! htNpcData中不存在该NPC数据!\\u3000NPC ID = ':'Lỗi! Không có dữ liệu NPC này! NPC ID = ',
'与NPC交互完成，移除NPC数据!\\u3000NPC ID = ':'Đã tương tác xong với NPC, xóa dữ liệu NPC! NPC ID = ',
'Warning!!! 任务哈希表中不存在该NPC数据!':'Cảnh báo! Không có NPC này trong bảng nhiệm vụ!',
'Warning!!! 该npc任务哈希表中不存在该组数据!重新请求!':'Cảnh báo! Không có nhóm dữ liệu này, đang yêu cầu lại!',
'已从服务器断开(2001)':'Đã mất kết nối máy chủ (2001)','已从服务器断开(2002)':'Đã mất kết nối máy chủ (2002)',
'镶嵌天书':'Khảm Thiên Thư','强化':'Cường Hóa','点数充值':'Nạp Điểm','明细查询':'Tra Cứu Chi Tiết',
}
KEEP = {'存','售','聊','昵称'}   # dung de so sanh chuoi tu may chu / do font, khong doi
root=sys.argv[1]; n=0
lit=re.compile(r'"((?:[^"\\\n]|\\.)*)"')
for dp,dn,fn in os.walk(root):
    for f in fn:
        if not f.endswith('.java'): continue
        p=os.path.join(dp,f); s=open(p,encoding='utf8').read()
        def rep(m):
            global n
            k=m.group(1)
            if k in KEEP or k not in T: return m.group(0)
            n+=1; return '"'+T[k]+'"'
        t=lit.sub(rep,s)
        if t!=s: open(p,'w',encoding='utf8').write(t)
print('replaced',n)
