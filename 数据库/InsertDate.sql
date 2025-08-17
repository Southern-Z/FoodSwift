-- 插入管理员数据（USER_TYPE=admin）
INSERT INTO `USER` (
    USER_NAME, PASSWORD, USER_TYPE, NAME, GENDER, TELEPHONE, URL, BALANCE, STATUS, ADDRESS, IDCARD
) VALUES
('admin', 'adminpass', 'admin', '系统管理员', '男', '13800000000', NULL, 0.00, 1, '系统总部', NULL);

-- 插入商家数据（USER_TYPE=business）
INSERT INTO `USER` (
    USER_NAME, PASSWORD, USER_TYPE, NAME, GENDER, TELEPHONE, URL, BALANCE, STATUS, 
    ADDRESS, IDCARD, SHOPNAME
) VALUES
('shop1', 'shoppass1', 'business', '张老板', '男', '13800138001', NULL, 118.00, 1, 
 '北京市朝阳区1号', '110101199001011111', '美味中餐馆'),
('shop2', 'shoppass2', 'business', '李经理', '女', '13800138002', NULL, 88.00, 1, 
 '上海市浦东区2号', '310101199002022222', '甜蜜甜品屋'),
('shop3', 'shoppass3', 'business', '王店长', '男', '13800138003', NULL, 18.00, 1, 
 '广州市天河区3号', '440101199003033333', '鲜果饮品站');

-- 插入顾客数据（USER_TYPE=customer）
INSERT INTO `USER` (
    USER_NAME, PASSWORD, USER_TYPE, NAME, GENDER, TELEPHONE, URL, BALANCE, STATUS, 
    ADDRESS, IDCARD, BIRTHDAY
) VALUES
('user1', 'userpass1', 'customer', '张三', '男', '13900139001', NULL, 500.00, 1, 
 '北京市海淀区101室', NULL, '1990-01-01'),
('user2', 'userpass2', 'customer', '李四', '女', '13900139002', NULL, 300.00, 1, 
 '上海市徐汇区202室', NULL, '1995-05-05'),
('user3', 'userpass3', 'customer', '王五', '男', '13900139003', NULL, 1000.00, 1, 
 '广州市越秀区303室', NULL, '1985-10-10');

-- 插入配送员数据（USER_TYPE=deliverman）
INSERT INTO `USER` (
    USER_NAME, PASSWORD, USER_TYPE, NAME, GENDER, TELEPHONE, URL, BALANCE, STATUS, 
    ADDRESS, IDCARD, VTYPE, VBRAND
) VALUES
('rider1', 'riderpass1', 'deliverman', '赵师傅', '男', '13700137001', NULL, 5.00, 1, 
 '北京市丰台区4号', '320105199001153015', '电动车', '雅迪'),
('rider2', 'riderpass2', 'deliverman', '钱小哥', '男', '13700137002', NULL, 5.00, 1, 
 '上海市静安区5号', '110101198510202123', '摩托车', '本田'),
('rider3', 'riderpass3', 'deliverman', '孙女士', '女', '13700137003', NULL, 10.00, 1, 
 '广州市海珠区6号', '440305200005085678', '电动车', '小牛');
 
 -- 商品表（BUSINESS_ID关联USER表中商家的ID，即上面插入的shop1=2, shop2=3, shop3=4）
INSERT INTO PRODUCT (
    BUSINESS_ID, NAME, PRICE, STOCK, TYPE, DESCRIPTION, URL
) VALUES
-- 商家1（美味中餐馆）的商品
(2, '鱼香肉丝', 38.00, 50, '主食', '经典川菜，微辣可口', 'https://img95.699pic.com/photo/50095/2639.jpg_wh860.jpg'),
(2, '宫保鸡丁', 42.00, 40, '主食', '花生脆香，鸡肉嫩滑', 'https://cp1.douguo.com/upload/caiku/f/6/1/yuan_f6f4d6f4430d85d71901ad343ec23121.jpg'),
(2, '麻婆豆腐', 28.00, 60, '主食', '麻辣鲜香，入口即化', 'https://img95.699pic.com/photo/50114/0269.jpg_wh860.jpg'),
(2, '水煮鱼', 68.00, 30, '主食', '鲜嫩鱼片，麻辣过瘾', 'https://ts1.tc.mm.bing.net/th/id/OIP-C.WzFJRWX8jWL61WQ6i-kU9AHaJK?rs=1&pid=ImgDetMain&o=7&rm=3'),
(2, '回锅肉', 45.00, 35, '主食', '肥而不腻，香辣下饭', 'https://cp1.douguo.com/upload/caiku/c/a/7/yuan_ca53570be31911ffc5db9188ec5e4177.jpg'),
(2, '拍黄瓜', 10.00, 100, '小食', '爽脆开胃小菜', 'https://n.sinaimg.cn/sinakd10112/293/w640h453/20220711/1f0e-4791105ffe7cc427e560a1f6b5fa6416.png'),
(2, '炸春卷', 15.00, 80, '小食', '外酥里嫩，蔬菜馅', 'https://img95.699pic.com/photo/60024/2996.jpg_wh860.jpg'),
(2, '炸生蚝', 68.00, 0, '小食', '生蚝肉炸制，香脆可口','https://ts3.tc.mm.bing.net/th/id/OIP-C.4vXbXikXKDgDJg6qgY2FiwAAAA?rs=1&pid=ImgDetMain&o=7&rm=3'),

-- 商家2（甜蜜甜品屋）的商品
(3, '芒果布丁', 18.00, 100, '甜品', '新鲜芒果制作，口感Q弹', 'https://img95.699pic.com/photo/50248/7780.jpg_wh860.jpg'),
(3, '提拉米苏', 25.00, 80, '甜品', '意式经典，咖啡风味', 'https://img95.699pic.com/photo/60033/1921.jpg_wh860.jpg'),
(3, '草莓蛋糕', 32.00, 60, '甜品', '新鲜草莓装饰，奶油绵密', 'https://img95.699pic.com/photo/40243/6994.jpg_wh860.jpg'),
(3, '巧克力慕斯', 28.00, 70, '甜品', '浓郁巧克力，入口即化', 'https://img95.699pic.com/photo/60038/8002.jpg_wh860.jpg'),
(3, '红豆双皮奶', 15.00, 120, '甜品', '传统广式甜品，奶香浓郁', 'https://puui.qpic.cn/vpic_cover/d0753vlc02l/d0753vlc02l_hz.jpg'),
(3, '蛋挞', 8.00, 150, '小食', '葡式风味，酥皮香脆', 'https://img95.699pic.com/photo/60017/2138.jpg_wh300.jpg'),

-- 商家3（鲜果饮品站）的商品
(4, '珍珠奶茶', 15.00, 200, '饮品', '经典台式奶茶，珍珠Q弹', 'https://img95.699pic.com/photo/60020/3090.jpg_wh860.jpg'),
(4, '鲜榨橙汁', 12.00, 150, '饮品', '100%鲜橙现榨', 'https://ns-strategy.cdn.bcebos.com/ns-strategy/upload/fc_big_pic/part-00116-1238.jpg'),
(4, '冰美式咖啡', 18.00, 100, '饮品', '现磨咖啡豆，提神醒脑', 'https://www.gafei.com/uploadfile/202210/703d5537a9c25fc.jpg'),
(4, '抹茶拿铁', 22.00, 80, '饮品', '日本抹茶粉，奶泡绵密', 'https://pic2.zhimg.com/v2-c5dbcdb49c72209ffca26283343debce_720w.jpg'),
(4, '柠檬红茶', 10.00, 180, '饮品', '红茶基底，新鲜柠檬', 'https://ts3.tc.mm.bing.net/th/id/OIP-C.3rLHaGcxFYynkzeo9gr3TQHaKe?rs=1&pid=ImgDetMain&o=7&rm=3'),
(4, '薯条', 12.00, 120, '小食', '金黄酥脆，番茄酱搭配', 'https://img.alicdn.com/i2/2207957862679/O1CN01Fhv5G91Vf1sP2oQ55_!!2207957862679.jpg'),
(4, '鸡米花', 18.00, 90, '小食', '鸡肉粒炸制，香脆可口', 'https://ts1.tc.mm.bing.net/th/id/R-C.6191115afc77810f3bc2ed928aa9e1e8?rik=1Se%2foNieSAt0Ag&riu=http%3a%2f%2f9453848.s21i.faiusr.com%2f2%2fABUIABACGAAg5-nd4wUomfX67wYw7gU47gU.jpg&ehk=AIQ75MATg3ECHn0nGblufYokYNN5Tu%2bCvMWon71J6dk%3d&risl=&pid=ImgRaw&r=0');

-- 订单表（CUSTOMER_ID关联USER表中顾客ID，DELIVERMAN_ID关联骑手ID）
-- 顾客ID：user1=5, user2=6, user3=7；骑手ID：rider1=8, rider2=9, rider3=10
-- 订单表（CUSTOMER_ID关联顾客ID，BUSINESS_ID关联商家ID，DELIVERMAN_ID关联骑手ID）
-- 顾客ID：user1=5, user2=6, user3=7；商家ID：shop1=2, shop2=3, shop3=4；骑手ID：rider1=8, rider2=9, rider3=10
INSERT INTO `ORDER` (
    CUSTOMER_ID, BUSINESS_ID, DELIVERMAN_ID, CREATE_TIME, FINISH_TIME, TOTAL_AMOUNT, 
    STATUS, DELIVERY_ADDRESS, CONTACT_PHONE, REMARK
) VALUES
-- user1（ID=5）的订单
-- 订单1：购买商家1（shop1=2）的商品
(5, 2, 8, '2025-06-01 12:00:00', '2025-06-01 12:40:00', 85, 3, '北京市海淀区101室', '13900139001', '不要放香菜'),
-- 订单2：购买商家1（shop1=2）的商品
(5, 2, 9, '2025-06-02 18:30:00', '2025-06-02 19:10:00', 43, 3, '北京市海淀区101室', '13900139001', '多放辣椒'),
-- 订单3：购买商家2（shop2=3）的商品
(5, 3, 10, '2025-06-03 14:15:00', '2025-06-03 14:55:00', 93, 3, '北京市海淀区101室', '13900139001', '生日蛋糕请写祝福语'),
-- 订单4：购买商家3（shop3=4）的商品
(5, 4, 8, '2025-06-04 11:20:00', NULL, 35, 2, '北京市海淀区101室', '13900139001', '少冰'),
-- 订单5：购买商家1（shop1=2）的商品
(5, 2, NULL, '2025-06-05 19:00:00', NULL, 50, 1, '北京市海淀区101室', '13900139001', NULL),

-- user2（ID=6）的订单
-- 订单6：购买商家3（shop3=4）的商品
(6, 4, 10, '2025-06-07 15:30:00', '2025-06-07 16:05:00', 23, 3, '上海市徐汇区202室', '13900139002', '加急配送'),
-- 订单7：购买商家2（shop2=3）的商品
(6, 3, 8, '2025-06-08 10:00:00', NULL, 41, 2, '上海市徐汇区202室', '13900139002', '下午3点后配送');



INSERT INTO ORDER_PRODUCT (
    ORDER_ID, PRODUCT_ID, QUANTITY, UNIT_PRICE, 
    PRODUCT_NAME, PRODUCT_TYPE, PRODUCT_URL
) VALUES
-- 订单1: 鱼香肉丝x1 + 宫保鸡丁x1
(1, 1, 1, 38.00, '鱼香肉丝', '主食', 'https://img95.699pic.com/photo/50095/2639.jpg_wh860.jpg'),
(1, 2, 1, 42.00, '宫保鸡丁', '主食', 'https://cp1.douguo.com/upload/caiku/f/6/1/yuan_f6f4d6f4430d85d71901ad343ec23121.jpg'),

-- 订单2: 麻婆豆腐x1 + 拍黄瓜x1
(2, 3, 1, 28.00, '麻婆豆腐', '主食', 'https://img95.699pic.com/photo/50114/0269.jpg_wh860.jpg'),
(2, 6, 1, 10.00, '拍黄瓜', '小食', 'https://n.sinaimg.cn/sinakd10112/293/w640h453/20220711/1f0e-4791105ffe7cc427e560a1f6b5fa6416.png'),

-- 订单3: 草莓蛋糕x2 + 蛋挞x3
(3, 11, 2, 32.00, '草莓蛋糕', '甜品', 'https://img95.699pic.com/photo/40243/6994.jpg_wh860.jpg'),
(3, 13, 3, 8.00, '蛋挞', '小食', 'https://img95.699pic.com/photo/60017/2138.jpg_wh300.jpg'),

-- 订单4: 珍珠奶茶x2
(4, 15, 2, 15.00, '珍珠奶茶', '饮品', 'https://img95.699pic.com/photo/60020/3090.jpg_wh860.jpg'),

-- 订单5: 回锅肉x1
(5, 5, 1, 45.00, '回锅肉', '主食', 'https://cp1.douguo.com/upload/caiku/c/a/7/yuan_ca53570be31911ffc5db9188ec5e4177.jpg'),

-- 订单6: 冰美式咖啡x1
(6, 17, 1, 18.00, '冰美式咖啡', '饮品', 'https://www.gafei.com/uploadfile/202210/703d5537a9c25fc.jpg'),

-- 订单7: 芒果布丁x2
(7, 9, 2, 18.00, '芒果布丁', '甜品', 'https://img95.699pic.com/photo/50248/7780.jpg_wh860.jpg');


-- 评论表（CUSTOMER_ID关联USER表中顾客ID）
INSERT INTO COMMENT ( 
    CUSTOMER_ID, CUSTOMER_NAME, RATING, TIME, CONTENT, LIKES, DISLIKES
) VALUES
(5, '张三', 5, '2025-06-01 13:00:00', '鱼香肉丝味道正宗，配送很快！', 5, 0),
(5, '张三', 4, '2025-06-02 19:30:00', '麻婆豆腐很下饭，分量足', 3, 1),
(6, '李四', 5, '2025-06-07 16:30:00', '咖啡很香浓，提神效果棒', 80, 0);

-- 评论图片表
INSERT INTO COMMENT_IMAGE (COMMENT_ID, IMAGE_URL, SORT_ORDER) VALUES
-- 评论1（张三的第一条评论）的图片
(1, 'https://ts2.tc.mm.bing.net/th/id/OIP-C.puYd4pbOlEh-ydKckxLttgHaJ4?rs=1&pid=ImgDetMain&o=7&rm=3', 1),
(1, 'https://img-baofun.zhhainiao.com/pcwallpaper_ugc_mobile/static/d2a51ba5fa1e5cd0d5266393fb121407.jpg?x-oss-process=image%2fresize%2cm_lfit%2cw_640%2ch_1138', 2),

-- 评论2（张三的第二条评论）的图片
(2, 'https://img.redocn.com/sheying/20140812/bingmeishikafei_2893293.jpg', 1),

-- 评论3（李四的评论）的图片
(3, 'https://img.redocn.com/sheying/20140812/bingmeishikafei_2893293.jpg', 1),
(3, 'https://img95.699pic.com/photo/50768/3701.jpg_wh860.jpg', 2),
(3, 'https://pic.52112.com/180420/180420_254/4JkAOfpFyF_small.jpg', 3);

INSERT INTO WALLET_FLOW (
    USER_ID, USER_TYPE, AMOUNT, TYPE, TRADE_NO, TRADE_TIME, RELATED_ORDER
) VALUES
-- 用户充值记录（USER_ID关联顾客ID）
(5, 'customer', 500.00, 'recharge', 'RC20230601100001', '2025-05-28 09:30:00', NULL),
(5, 'customer', 300.00, 'recharge', 'RC20230601100002', '2025-05-30 14:15:00', NULL),
(6, 'customer', 300.00, 'recharge', 'RC20230602100001', '2025-05-29 10:20:00', NULL),
(7, 'customer', 1000.00, 'recharge', 'RC20230603100001', '2025-05-31 11:45:00', NULL),

-- 订单支付记录（USER_ID关联顾客ID）
(5, 'customer', -76.00, 'payment', 'PY20230601120001', '2025-06-01 12:00:00', 1),
(5, 'customer', -38.00, 'payment', 'PY20230602183001', '2025-06-02 18:30:00', 2),
(5, 'customer', -88.00, 'payment', 'PY20230603141501', '2025-06-03 14:15:00', 3),
(5, 'customer', -30.00, 'payment', 'PY20230604112001', '2025-06-04 11:20:00', 4),
(5, 'customer', -45.00, 'payment', 'PY20230605190001', '2025-06-05 19:00:00', 5),
(6, 'customer', -18.00, 'payment', 'PY20230607153001', '2025-06-07 15:30:00', 6),
(6, 'customer', -36.00, 'payment', 'PY20230608100001', '2025-06-08 10:00:00', 7),

-- 商家收入（USER_ID关联商家ID：shop1=2, shop2=3, shop3=4）
(2, 'business', 71.00, 'income', 'IN20230601124001', '2025-06-01 12:40:00', 1),
(2, 'business', 33.00, 'income', 'IN20230602191001', '2025-06-02 19:10:00', 2),
(3, 'business', 83.00, 'income', 'IN20230603145501', '2025-06-03 14:55:00', 3),
(4, 'business', 13.00, 'income', 'IN20230607160501', '2025-06-07 16:05:00', 6),

-- 配送员收入（USER_ID关联骑手ID：rider1=8, rider2=9, rider3=10）
(8, 'deliverman', 5.00, 'income', 'IN20230601124002', '2025-06-01 12:40:00', 1),
(9, 'deliverman', 5.00, 'income', 'IN20230602191002', '2025-06-02 19:10:00', 2),
(10, 'deliverman', 5.00, 'income', 'IN20230603145502', '2025-06-03 14:55:00', 3),
(10, 'deliverman', 5.00, 'income', 'IN20230607160502', '2025-06-07 16:05:00', 6);