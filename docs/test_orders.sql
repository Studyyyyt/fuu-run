-- ============================================
-- T-018: 测试订单数据插入脚本
-- 用于验证订单管理功能
-- ============================================

-- 1. 插入测试用户（微信小程序端）
INSERT INTO user_wx (uid, openid, avatar, nickname, phone, points, is_provider, can_order, can_take, community_id, provider_type, provider_status, realname, gender, credit_score) VALUES
(200, 'openid_test_user_001', 'https://example.com/avatar1.jpg', '用户A', '13800138001', 100, 0, 1, 0, 4, NULL, 0, '张三', 1, 100),
(201, 'openid_test_provider_001', 'https://example.com/avatar2.jpg', '服务者B', '13800138002', 50, 1, 1, 1, 4, '帮取送', 1, '李四', 1, 100),
(202, 'openid_test_user_002', 'https://example.com/avatar3.jpg', '用户C', '13800138003', 80, 0, 1, 0, 4, NULL, 0, '王五', 2, 95);

-- 2. 插入测试订单（主表）
-- 订单ID使用大数字，避免与雪花算法生成的ID冲突
INSERT INTO order_main (id, community_id, service_type, tag, weight, start_address, end_address, detail, is_timed, specified_time, auto_cancel_ttl, gender, estimated_price, total_amount, status, create_time, user_id, provider_id) VALUES
-- 订单1：帮取送，待接单
(1000000000001, 4, 0, '外卖', '1kg',
 '{"title":"麦当劳","detail":"金拱门店","lon":"119.2000","lat":"26.1000","name":"张三","phone":"13800138001"}',
 '{"title":"阳光小区","detail":"3号楼201室","lon":"119.2100","lat":"26.1100","name":"张三","phone":"13800138001"}',
 '帮忙取个麦当劳', 0, NULL, 1800, 2, NULL, 5.00, 1, DATE_SUB(NOW(), INTERVAL 30 MINUTE), 200, NULL),

-- 订单2：帮取送，配送中
(1000000000002, 4, 0, '快递', '2kg',
 '{"title":"菜鸟驿站","detail":"小区北门","lon":"119.2000","lat":"26.1000","name":"李四","phone":"13800138002"}',
 '{"title":"阳光小区","detail":"5号楼302室","lon":"119.2100","lat":"26.1100","name":"李四","phone":"13800138002"}',
 '取个快递', 0, NULL, 1800, 2, NULL, 3.00, 2, DATE_SUB(NOW(), INTERVAL 2 HOUR), 200, 201),

-- 订单3：代买，已送达
(1000000000003, 4, 1, '超市', NULL,
 '{"title":"永辉超市","detail":"大学城店","lon":"119.2000","lat":"26.1000","name":"王五","phone":"13800138003"}',
 '{"title":"阳光小区","detail":"1号楼101室","lon":"119.2100","lat":"26.1100","name":"王五","phone":"13800138003"}',
 '买瓶可乐和薯片', 0, NULL, 3600, 2, 15.50, 18.50, 4, DATE_SUB(NOW(), INTERVAL 4 HOUR), 202, 201),

-- 订单4：万能服务，已完成
(1000000000004, 4, 2, '家政', NULL, NULL,
 '{"title":"阳光小区","detail":"2号楼1501室","lon":"119.2100","lat":"26.1100","name":"张三","phone":"13800138001"}',
 '帮忙打扫卫生', 1, DATE_ADD(NOW(), INTERVAL 2 DAY), 7200, 2, NULL, 80.00, 10, DATE_SUB(NOW(), INTERVAL 1 DAY), 200, 201),

-- 订单5：帮取送，已取消
(1000000000005, 4, 0, '文件', '0.5kg',
 '{"title":"图书馆","detail":"二楼服务台","lon":"119.2000","lat":"26.1000","name":"张三","phone":"13800138001"}',
 '{"title":"阳光小区","detail":"3号楼201室","lon":"119.2100","lat":"26.1100","name":"张三","phone":"13800138001"}',
 '取一份文件', 0, NULL, 1800, 2, NULL, 2.00, 5, DATE_SUB(NOW(), INTERVAL 5 HOUR), 200, NULL),

-- 订单6：代买，待支付
(1000000000006, 4, 1, '药品', NULL,
 '{"title":"药店","detail":"小区门口","lon":"119.2000","lat":"26.1000","name":"王五","phone":"13800138003"}',
 '{"title":"阳光小区","detail":"6号楼401室","lon":"119.2100","lat":"26.1100","name":"王五","phone":"13800138003"}',
 '买一盒感冒药', 0, NULL, 900, 2, 25.00, 28.00, 0, DATE_SUB(NOW(), INTERVAL 10 MINUTE), 202, NULL),

-- 订单7：帮取送，已申诉
(1000000000007, 4, 0, '餐食', '1.5kg',
 '{"title":"肯德基","detail":"大学城店","lon":"119.2000","lat":"26.1000","name":"张三","phone":"13800138001"}',
 '{"title":"阳光小区","detail":"8号楼505室","lon":"119.2100","lat":"26.1100","name":"张三","phone":"13800138001"}',
 '取肯德基套餐', 0, NULL, 1800, 2, NULL, 35.00, 11, DATE_SUB(NOW(), INTERVAL 6 HOUR), 200, 201);

-- 3. 插入订单支付记录
INSERT INTO order_payment (order_id, additional_amount, actual_payment, payment_status, payment_time, is_couponed, coupon_id, discount_amount) VALUES
(1000000000001, 3.00, 5.00, 1, DATE_SUB(NOW(), INTERVAL 30 MINUTE), 0, NULL, NULL),
(1000000000002, 1.00, 3.00, 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), 0, NULL, NULL),
(1000000000003, 3.00, 18.50, 1, DATE_SUB(NOW(), INTERVAL 4 HOUR), 0, NULL, NULL),
(1000000000004, 0.00, 80.00, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), 0, NULL, NULL),
(1000000000005, 0.00, 2.00, 0, NULL, 0, NULL, NULL),
(1000000000006, 3.00, 28.00, 0, NULL, 0, NULL, NULL),
(1000000000007, 5.00, 35.00, 1, DATE_SUB(NOW(), INTERVAL 6 HOUR), 0, NULL, NULL);

-- 4. 插入订单进度记录
INSERT INTO order_progress (order_id, accepted_time, delivering_time, delivered_time, completed_time, completed_type, cancel_time, cancel_reason, cancel_user_type, cancel_user_id) VALUES
-- 订单1：待接单（无进度）
(1000000000001, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
-- 订单2：配送中（已接单、已配送）
(1000000000002, DATE_SUB(NOW(), INTERVAL 90 MINUTE), DATE_SUB(NOW(), INTERVAL 30 MINUTE), NULL, NULL, NULL, NULL, NULL, NULL, NULL),
-- 订单3：已送达（已接单、已配送、已送达）
(1000000000003, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 30 MINUTE), NULL, NULL, NULL, NULL, NULL, NULL),
-- 订单4：已完成
(1000000000004, DATE_SUB(NOW(), INTERVAL 20 HOUR), DATE_SUB(NOW(), INTERVAL 18 HOUR), DATE_SUB(NOW(), INTERVAL 16 HOUR), DATE_SUB(NOW(), INTERVAL 15 HOUR), 0, NULL, NULL, NULL, NULL),
-- 订单5：已取消
(1000000000005, NULL, NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 4 HOUR), '用户取消', 0, 200),
-- 订单6：待支付（无进度）
(1000000000006, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
-- 订单7：已申诉（已完成后申诉）
(1000000000007, DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 0, NULL, NULL, NULL, NULL);

-- 5. 插入一条订单申诉记录
INSERT INTO order_appeal (order_id, community_id, appeal_time, appeal_reason, appeal_status, update_time, remarks, update_id, update_type) VALUES
(1000000000007, 4, DATE_SUB(NOW(), INTERVAL 5 HOUR), '服务者未按约定时间送达', 2, NULL, NULL, NULL, NULL);
