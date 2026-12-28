-- 本示例种子数据：MySQL 8 专用
-- 整份种子归入一个 seed_state 种子组 `auth-core-demo-v1`：
-- 首次执行时写入全部固定主键数据并在组末记录 seed_key；重复执行时整组跳过。
-- 人工删除或修改的种子行不会在重跑时复活或覆盖。

-- ============================================================
-- 1. 示例用户与权限串（AuthCurrentUserContextHolder 的数据来源）
--    alice=工单管理员, bob=只读角色, dave=部门角色(双位置组合), erin=权限串含引号载荷
--    frank=只持有一条继承型串 DEPTINHERIT__100（该串的管辖用例见 /deptInherit/ledger）
--    carol 故意没有任何行，用来演"权限集合为空即拒绝"
-- ============================================================
INSERT IGNORE INTO `demo_user_auth` (`pk`, `username`, `auth_str`, `auth_desc`)
SELECT 1, 'alice', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_user_auth` (`pk`, `username`, `auth_str`, `auth_desc`)
SELECT 2, 'alice', 'USER__1', 'USER__爱丽丝'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_user_auth` (`pk`, `username`, `auth_str`, `auth_desc`)
SELECT 3, 'bob', 'ROLE__20', 'ROLE__只读角色'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_user_auth` (`pk`, `username`, `auth_str`, `auth_desc`)
SELECT 4, 'dave', 'DEPT_ROLE__100_20', 'DEPT_ROLE__研发部_资产角色'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
-- frank 只持有继承型串，没有角色：用来证明"谁能进 /deptInherit/ledger"完全由这条串决定
INSERT IGNORE INTO `demo_user_auth` (`pk`, `username`, `auth_str`, `auth_desc`)
SELECT 5, 'frank', 'DEPTINHERIT__100', 'DEPTINHERIT__研发部'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
-- erin 的权限串本身含单引号，用来验证权限串只作为数据参与比对、不会被解释成语句片段
INSERT IGNORE INTO `demo_user_auth` (`pk`, `username`, `auth_str`, `auth_desc`)
SELECT 6, 'erin', 'ROLE__9'' OR ''1''=''1', 'ROLE__9'' OR ''1''=''1'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 2. 业务数据：客户
-- ============================================================
INSERT IGNORE INTO `demo_customer` (`id`, `name`)
SELECT 101, '归属客户A' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_customer` (`id`, `name`)
SELECT 102, '归属客户B' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_customer` (`id`, `name`)
SELECT 201, '下单客户A' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_customer` (`id`, `name`)
SELECT 202, '下单客户B' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 3. 业务数据：工单（两个客户外键，用来区分同一张表的两个别名实例）
-- ============================================================
INSERT IGNORE INTO `demo_work_order` (`id`, `title`, `customer_id`, `booking_customer_id`, `amount`, `status`)
SELECT 1, '工单一', 101, 201, 100, 'open' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_work_order` (`id`, `title`, `customer_id`, `booking_customer_id`, `amount`, `status`)
SELECT 2, '工单二', 102, 201, 200, 'open' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_work_order` (`id`, `title`, `customer_id`, `booking_customer_id`, `amount`, `status`)
SELECT 3, '工单三', 101, 202, 300, 'open' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_work_order` (`id`, `title`, `customer_id`, `booking_customer_id`, `amount`, `status`)
SELECT 4, '工单四', 102, 202, 400, 'draft' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_work_order` (`id`, `title`, `customer_id`, `booking_customer_id`, `amount`, `status`)
SELECT 5, '工单五', 101, 201, 500, 'draft' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_work_order` (`id`, `title`, `customer_id`, `booking_customer_id`, `amount`, `status`)
SELECT 6, '工单六', 102, 202, 600, 'draft' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 4. 业务数据：资产（主键列名 asset_id，非 id）
-- ============================================================
INSERT IGNORE INTO `demo_asset` (`asset_id`, `name`, `dept`)
SELECT 101, '投影仪', '研发部' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_asset` (`asset_id`, `name`, `dept`)
SELECT 102, '白板', '研发部' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_asset` (`asset_id`, `name`, `dept`)
SELECT 103, '服务器', '研发部' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 5. 权限槽位：工单
--    edit 给 alice 的 1/2/3；approve 给 alice 的 4/5 与 bob 的 1
--    unified（数据范围列表用）给 alice 的 1/2/4 与 bob 的 1
--    工单 2 故意没有 approve 行，供"授权后翻盘、清空后回归"用
-- ============================================================
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 1, 'work_order', 1, 'edit', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 2, 'work_order', 2, 'edit', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 3, 'work_order', 3, 'edit', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 4, 'work_order', 4, 'approve', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 5, 'work_order', 5, 'approve', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 6, 'work_order', 1, 'approve', 'ROLE__20', 'ROLE__只读角色'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 7, 'work_order', 1, 'unified', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 8, 'work_order', 2, 'unified', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 9, 'work_order', 4, 'unified', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 10, 'work_order', 1, 'unified', 'ROLE__20', 'ROLE__只读角色'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 6. 权限槽位：资产（dave 的部门角色；编辑给 101/103，列表给 101/102，故意错开）
-- ============================================================
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 11, 'asset', 101, 'edit', 'DEPT_ROLE__100_20', 'DEPT_ROLE__研发部_资产角色'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 12, 'asset', 103, 'edit', 'DEPT_ROLE__100_20', 'DEPT_ROLE__研发部_资产角色'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 13, 'asset', 101, 'unified', 'DEPT_ROLE__100_20', 'DEPT_ROLE__研发部_资产角色'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 14, 'asset', 102, 'unified', 'DEPT_ROLE__100_20', 'DEPT_ROLE__研发部_资产角色'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 7. 权限槽位：多表语句的关联表（同一个 demo_customer，两个别名各一个槽位）
--    挂 cu（归属客户）只能看到 1/3/5，挂 cb（下单客户）只能看到 3/4/6
-- ============================================================
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 15, 'customer_link', 101, 'unified', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 16, 'customer_link', 202, 'unified', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 8. 权限槽位：批量上限（1..100 只授了 1，用来证明"判定确实发生"；101 条应直接失败且不打库）
-- ============================================================
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 17, 'bulk_probe', 1, 'unified', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 9. 权限槽位：探针模块 probe（专供 AuthDataAdaptor 的授权/清空/读回，不碰任何真实业务数据）
--    801 已授予 alice 的 ROLE__10；802/803 故意没有行
-- ============================================================
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 18, 'probe', 801, 'edit', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 10. 权限槽位：引号载荷（ Erin 的权限串含单引号；900 命中、901 不命中 ）
--     该模块没有任何数据范围声明引用它，因此不会走进按字面量拼接的 range 路径
-- ============================================================
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 19, 'quote_probe', 900, 'unified', 'ROLE__9'' OR ''1''=''1', 'ROLE__9'' OR ''1''=''1'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 11. 菜单授权：路径是应用内路径（不含 /coredemo 前缀）
--     带 @AuthMenu 的行级判定探针端点，把两种相关角色都授上，
--     这样这些端点上观察到的任何拒绝都只可能来自行级判定，而不是菜单鉴权
--     /probe/* 与 /quoteProbe/* 不带 @AuthMenu，因此这里不登记
-- ============================================================
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 1, '/classLevel/all', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 2, '/methodLevel/guarded', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 3, '/methodLevel/noDoc', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 4, '/classNoDoc/all', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
-- 同名文案的两个端点：只把 A 授给 ROLE__20，B 不授给任何人，用来证明两行相互独立
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 5, '/methodLevel/sameDocA', 'ROLE__20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
-- 继承型标记只授予 frank：核心层按串的整值相等判定，"下级部门"这层语义由持有方怎么装配决定
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 6, '/deptInherit/ledger', 'DEPTINHERIT__100' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
-- 工单写端点：alice 与 bob 都能进菜单，差异只体现在行级判定上
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 7, '/workOrder/update', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 8, '/workOrder/update', 'ROLE__20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 9, '/workOrder/approve', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 10, '/workOrder/approve', 'ROLE__20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 11, '/workOrder/batchApprove', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 12, '/workOrder/batchApprove', 'ROLE__20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
-- 资产写端点：dave 的部门角色，外加 alice 用于对照
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 13, '/asset/update', 'DEPT_ROLE__100_20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 14, '/asset/update', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 15, '/asset/updateIntegerForm', 'DEPT_ROLE__100_20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 16, '/asset/batchUpdate', 'DEPT_ROLE__100_20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 17, '/asset/scattered', 'DEPT_ROLE__100_20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
-- 权限管理端点：菜单层给 alice 与 bob，行级层只给持有 demo_admin 槽位的 alice。
-- bob 能进管理接口、但动不了槽位，C22 才真正验证行级管辖
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 18, '/authData/grant', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 19, '/authData/grant', 'ROLE__20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 20, '/authData/remove', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 21, '/authData/remove', 'ROLE__20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 22, '/authData/fill', 'ROLE__10' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
INSERT IGNORE INTO `demo_menu_auth` (`pk`, `path`, `auth_str`)
SELECT 23, '/authData/fill', 'ROLE__20' WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- ============================================================
-- 12. 管理槽位：/authData/* 自身的行级管辖（固定数据ID 900）
-- ============================================================
INSERT IGNORE INTO `demo_auth_data` (`pk`, `biz_module`, `biz_data_id`, `action`, `auth_str`, `auth_desc`)
SELECT 20, 'demo_admin', 900, 'unified', 'ROLE__10', 'ROLE__工单管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');

-- 组末记录种子组
INSERT IGNORE INTO `seed_state` (`id`, `seed_key`, `create_time`, `update_time`)
SELECT 1, 'auth-core-demo-v1', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-core-demo-v1');
