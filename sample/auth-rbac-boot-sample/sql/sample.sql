-- 示例种子数据：MySQL 8 专用
-- 依赖执行顺序：relation/dict/dict.sql -> relation/auth-rbac/auth-rbac.sql -> 本目录 schema.sql -> 本文件
-- 整份种子归入一个 seed_state 种子组 `auth-rbac-demo-v1`：
-- 首次执行时写入全部固定主键数据并在组末记录 seed_key；重复执行时整组跳过。
-- 人工删除或修改的种子行不会在重跑时复活或覆盖。

-- ----------------------------
-- Records of sys_auth_data
-- ----------------------------
INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`, `create_time`, `update_time`)
SELECT 1, 'testrange', 1, 'unified', 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`, `create_time`, `update_time`)
SELECT 2, 'testrange', 2, 'unified', 'ROLE__3', 'ROLE__普通角色', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`, `create_time`, `update_time`)
SELECT 3, 'testedit', 1, 'unified', 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`, `create_time`, `update_time`)
SELECT 4, 'testauthedit', 1, 'unified', 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`, `create_time`, `update_time`)
SELECT 5, 'testauthedit', 1, 'unified', 'USER_1', 'USER_系统用户', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_auth_menu
-- ----------------------------
INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 1, 1825734851692703744, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 2, 1823284778685722624, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 3, 1818496367898750876, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 4, 1818496367898750879, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 5, 1818496367898750979, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 6, 1818496367898750985, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 7, 1818496367898750991, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 8, 1825772501489168384, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 9, 1825734851692703749, 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- 部门继承：只授予部门 2（总部）的子孙部门成员，总部自己的人不在这条授权的覆盖范围内
INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`, `create_time`, `update_time`)
SELECT 10, 9100000000000000002, 'RELATIONDEPT__2', 'RELATIONDEPT__总部', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_dept
-- 层级：1 根部门 -> 2 总部 -> 3 研发部；4 外部合作部是另一棵根，与 2 没有层级关系。
-- 部门继承演示就靠这三个位置：2 的成员、2 的子部门(3) 成员、与 2 无关的部门(4) 成员
-- ----------------------------
INSERT IGNORE INTO `sys_dept` (`id`, `name`, `parent_id`, `create_time`, `update_time`)
SELECT 1, '根部门', 0, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_dept` (`id`, `name`, `parent_id`, `create_time`, `update_time`)
SELECT 2, '总部', 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_dept` (`id`, `name`, `parent_id`, `create_time`, `update_time`)
SELECT 3, '研发部', 2, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_dept` (`id`, `name`, `parent_id`, `create_time`, `update_time`)
SELECT 4, '外部合作部', 0, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_menu_api
-- ----------------------------
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750876, '/menu/api', '菜单路径相关接口', 0, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750877, '/menu/api/tree', '菜单路径相关接口>API菜单树列表', 1818496367898750876, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750878, '/menu/api/update', '菜单路径相关接口>修改API菜单', 1818496367898750876, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750879, '/menu/route', '菜单路由相关接口', 0, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750880, '/menu/route/tree', '菜单路由相关接口>路由菜单树列表', 1818496367898750879, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750979, '/rbac/dept', '部门管理', 0, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750980, '/rbac/dept/add', '部门管理>添加部门', 1818496367898750979, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750981, '/rbac/dept/delete', '部门管理>删除部门', 1818496367898750979, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750982, '/rbac/dept/list', '部门管理>部门列表', 1818496367898750979, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750983, '/rbac/dept/page', '部门管理>部门分页', 1818496367898750979, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750984, '/rbac/dept/update', '部门管理>修改部门', 1818496367898750979, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750985, '/rbac/role', '角色管理', 0, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750986, '/rbac/role/add', '角色管理>添加角色', 1818496367898750985, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750987, '/rbac/role/delete', '角色管理>删除角色', 1818496367898750985, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750988, '/rbac/role/list', '角色管理>角色列表', 1818496367898750985, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750989, '/rbac/role/page', '角色管理>角色分页', 1818496367898750985, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750990, '/rbac/role/update', '角色管理>修改角色', 1818496367898750985, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750991, '/rbac/user', '用户相关', 0, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750992, '/rbac/user/add', '用户相关>新增', 1818496367898750991, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750993, '/rbac/user/delete', '用户相关>d删除用户', 1818496367898750991, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750994, '/rbac/user/list', '用户相关>用户列表', 1818496367898750991, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750995, '/rbac/user/page', '用户相关>分页', 1818496367898750991, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1818496367898750996, '/rbac/user/update', '用户相关>更新', 1818496367898750991, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1823284778685722623, '/meeting', '会议管理', 0, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1823284778685722624, '/meetingRoomPrimary', '会议室管理', 1823284778685722623, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1823284778685722625, '/meetingRoomPrimary/add', '会议室管理>创建会议室', 1823284778685722624, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1823284778685722626, '/meetingRoomPrimary/add2', '会议室管理>创建会议室', 1823284778685722624, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1823284778685722627, '/meetingRoomPrimary/deleteById', '会议室管理>删除会议室', 1823284778685722624, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1823284778685722628, '/meetingRoomPrimary/update', '会议室管理>编辑会议室主权限', 1823284778685722624, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1823284778685722629, '/meetingRoomPrimary/pageRoom', '会议室管理>会议室主权限分类', 1823284778685722624, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825734851692703744, '/meetingRoom', '会议室信息管理', 1823284778685722623, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825734851692703745, '/meetingRoom/page', '会议室信息管理>分页查询可编辑会议室', 1825734851692703744, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825734851692703746, '/meetingRoom/updateById', '会议室信息管理>修改会议室', 1825734851692703744, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825734851692703747, '/meetingRoom/updateById2', '会议室信息管理>修改会议室2', 1825734851692703744, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825734851692703749, '/meetingRoomApprove', '会议室预约', 1823284778685722623, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825734851692703750, '/meetingRoomApprove/page', '会议室预约>分页查询可预约列表', 1825734851692703749, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825734851692703751, '/meetingRoomApprove/approve', '会议室预约>预约会议室', 1825734851692703749, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825772501489168384, '/test', '测试', 0, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825772501489168385, '/test/checkMenu', '测试>测试菜单控制', 1825772501489168384, NULL, 2, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 1825772501489168386, '/test/checkMenuNone', '测试>测试菜单控制无权限', 1825772501489168384, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- 部门继承演示的两行：路径与 DeptInheritDemoController 一一对应，auth_type 都取 1（基于自身权限），
-- 否则端点会去继承父菜单的 ROLE__1，演示不出"只有一条 RELATIONDEPT 授权"的判定结果。
-- ID 写死是为了让上面的 sys_auth_menu 有可引用的 api_id；菜单注册只会补种子里不存在的路径
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 9100000000000000001, '/deptInherit', '部门继承演示', 0, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `remark`, `auth_type`, `create_time`, `update_time`, `deleted`)
SELECT 9100000000000000002, '/deptInherit/rooms', '部门继承演示>总部下级可见', 9100000000000000001, NULL, 1, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_menu_route
-- ----------------------------
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 2, '首页', 0, '/home', NULL, 'home', '{"affix": true, "externalLinkUrl": null, "isExternalLinks": false}', 'el-icon-s-home', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 3, '文档', 0, '/docs', NULL, 'docs', NULL, 'el-icon-s-order', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 4, '组织机构管理', 0, '/organization', '/organization/user', 'layout/publics', NULL, 'el-icon-s-help', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 5, '部门管理', 4, '/organization/dept', NULL, 'organization/Dept', NULL, 'el-icon-s-platform', 0, 1818496367898750979, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 6, '用户管理', 4, '/organization/user', NULL, 'organization/User', NULL, 'el-icon-s-platform', 0, 1818496367898750991, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 7, '角色管理', 4, '/organization/role', NULL, 'organization/Role', NULL, 'el-icon-s-custom', 0, 1818496367898750985, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 8, '个人中心', 0, '/profile', NULL, 'profile', '{"hidden": true}', 'el-icon-star-on', 1, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 9, '菜单路由', 0, '/menu-route', '/route', 'layout/publics', NULL, 'el-icon-s-data', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 10, '路由菜单管理', 9, '/route', NULL, 'menu/RouteMenu', NULL, 'el-icon-s-operation', 0, 1818496367898750879, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 11, 'API菜单管理', 9, '/api', NULL, 'menu/ApiMenu', NULL, 'el-icon-s-operation', 0, 1818496367898750876, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 12, '权限框架测试', 0, '/test', '/test/datarange', 'layout/publics', NULL, 'el-icon-tickets', 0, 1825772501489168384, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 13, '@DataRange权限范围', 12, '/test/datarange', NULL, 'test/DataRange', NULL, 'el-icon-tickets', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 14, '@AuthMenu权限列表', 12, '/test/authmenu', NULL, 'test/AuthMenu', NULL, 'el-icon-tickets', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 15, '@AuthCheckDataOperation数据编辑', 12, '/test/authdataoperation', NULL, 'test/AuthCheckDataOperation', NULL, 'el-icon-tickets', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 16, '会议管理', 0, '/meeting', '/meeting/room', 'layout/publics', NULL, 'el-icon-tickets', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 17, '会议室管理', 16, '/meeting/room', '', 'meeting/MeetingRoomPrimary', NULL, 'el-icon-tickets', 0, 1823284778685722624, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 18, '会议室基本信息管理', 16, '/meeting/room-info', '', 'meeting/MeetingRoomInfo', NULL, 'el-icon-tickets', 0, 1825734851692703744, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 19, '会议室预约', 16, '/meeting/room-approve', '', 'meeting/MeetingRoomApprove', NULL, 'el-icon-tickets', 0, 1825734851692703750, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 101, '组件模板', 0, '/example', NULL, 'example', NULL, 'el-icon-s-platform', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 117, '组件例子', 101, '/demo', '/demo/filtering', 'layout/publics', NULL, 'el-icon-star-on', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 118, '筛选组件', 117, '/demo/filtering', NULL, 'demo/filtering/index', NULL, 'el-icon-s-marketing', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 119, '筛选组件详情', 117, '/demo/filtering-details', NULL, 'demo/filtering/component/details', '{"hidden": true}', 'el-icon-s-marketing', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 120, 'v-charts 图表', 117, '/demo/v-charts', NULL, 'demo/vCharts/index', NULL, 'el-icon-data-analysis', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 121, '大数据可视化', 117, 'externalLinkUrl', NULL, 'demo/bigData', '{"externalLinkUrl": "/big-data", "isExternalLinks": true}', 'el-icon-s-data', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 122, '仿电视开关机', 117, '/demo/tVSwitch', NULL, 'demo/tVSwitch/index', NULL, 'el-icon-s-platform', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 123, '富文本编辑器', 117, '/demo/mavonEditor', NULL, 'demo/mavonEditor/index', NULL, 'el-icon-edit-outline', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 124, '瀑布屏', 117, '/demo/waterfall', NULL, 'demo/waterfall/index', NULL, 'el-icon-reading', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 125, '论坛评价', 117, '/demo/comment', NULL, 'demo/comment/index', NULL, 'el-icon-chat-line-square', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 126, 'Tree 树形控件', 117, '/demo/treeControl', NULL, 'demo/treeControl/index', NULL, 'el-icon-finished', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 127, '天地图', 117, '/demo/tianditu', NULL, 'demo/tianditu/index', NULL, 'el-icon-location-information', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 128, '表格', 117, '/demo/table', NULL, 'demo/table/index', NULL, 'el-icon-tickets', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 129, '表单页', 101, '/forms', '/forms/basic-form', 'layout/publics', NULL, 'el-icon-notebook-2', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 130, '基础表单', 129, '/forms/basic-form', NULL, 'forms/basicForm/index', NULL, 'el-icon-cloudy', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 131, '分步表单', 129, '/forms/step-form', NULL, 'forms/stepForm/index', NULL, 'el-icon-partly-cloudy', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 132, '高级表单', 129, '/forms/advanced-form', NULL, 'forms/advancedForm/index', NULL, 'el-icon-cloudy-and-sunny', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 133, '工具类集合', 0, '/tools', NULL, 'tools', NULL, 'el-icon-setting', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`, `description`, `create_time`, `update_time`, `deleted`)
SELECT 134, '外链', 101, 'externalLinkUrl', NULL, NULL, '{"externalLinkUrl": "https://www.baidu.com", "isExternalLinks": true, "externalLinkType": "open"}', 'el-icon-link', 0, NULL, 1, NULL, '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT IGNORE INTO `sys_role` (`id`, `name`, `create_time`, `update_time`)
SELECT 1, '超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_role` (`id`, `name`, `create_time`, `update_time`)
SELECT 2, '管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_role` (`id`, `name`, `create_time`, `update_time`)
SELECT 3, '普通角色', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_role` (`id`, `name`, `create_time`, `update_time`)
SELECT 4, '会议室管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `phone`, `email`, `avatar_file_id`, `gender`, `create_time`, `update_time`)
SELECT 1, '系统用户', '系统用户', 'admin', '12110', '593655063@qq.com', NULL, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `phone`, `email`, `avatar_file_id`, `gender`, `create_time`, `update_time`)
SELECT 2, '系统用户2', '系统用户2', 'admin2', NULL, NULL, NULL, 2, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `phone`, `email`, `avatar_file_id`, `gender`, `create_time`, `update_time`)
SELECT 7, '测试MenuAuth', '测试MenuAuth', '测试MenuAuth', '6019521325', 'test@example.us', NULL, 2, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `phone`, `email`, `avatar_file_id`, `gender`, `create_time`, `update_time`)
SELECT 8, '外部协作用户', '外部协作用户', 'outsider', NULL, NULL, NULL, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `phone`, `email`, `avatar_file_id`, `gender`, `create_time`, `update_time`)
SELECT 9, '下级部门用户', '下级部门用户', 'subordinate', NULL, NULL, NULL, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_user_credential
-- 三个对照身份都要有凭证：没有凭证时装载器压根不产出权限体，
-- 拒绝的原因就变成"没权限体"而不是"层级关系不匹配"，对照不成立
-- ----------------------------
INSERT IGNORE INTO `sys_user_credential` (`id`, `user_id`, `password`, `remark`, `password_expired_time`, `account_locked_deadline`, `enabled`, `create_time`, `update_time`)
SELECT 1, 1, '{bcrypt}$2a$10$uCJpehGeWfvENTq.6LVrquPrGhZ9/QJXHmXmkNlu9cvnevFra1YdW', '123456', NULL, NULL, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user_credential` (`id`, `user_id`, `password`, `remark`, `password_expired_time`, `account_locked_deadline`, `enabled`, `create_time`, `update_time`)
SELECT 2, 2, '{bcrypt}$2a$10$uCJpehGeWfvENTq.6LVrquPrGhZ9/QJXHmXmkNlu9cvnevFra1YdW', '123456', NULL, NULL, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user_credential` (`id`, `user_id`, `password`, `remark`, `password_expired_time`, `account_locked_deadline`, `enabled`, `create_time`, `update_time`)
SELECT 3, 8, '{bcrypt}$2a$10$uCJpehGeWfvENTq.6LVrquPrGhZ9/QJXHmXmkNlu9cvnevFra1YdW', '123456', NULL, NULL, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user_credential` (`id`, `user_id`, `password`, `remark`, `password_expired_time`, `account_locked_deadline`, `enabled`, `create_time`, `update_time`)
SELECT 4, 9, '{bcrypt}$2a$10$uCJpehGeWfvENTq.6LVrquPrGhZ9/QJXHmXmkNlu9cvnevFra1YdW', '123456', NULL, NULL, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_user_dept
-- 三个对照身份：admin2 在总部(2)、subordinate 在研发部(3，总部的子部门)、outsider 在外部合作部(4，与总部无层级关系)
-- ----------------------------
INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`, `create_time`, `update_time`)
SELECT 1, 1, 1, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`, `create_time`, `update_time`)
SELECT 2, 2, 2, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`, `create_time`, `update_time`)
SELECT 3, 9, 3, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`, `create_time`, `update_time`)
SELECT 4, 8, 4, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- admin2 同时挂在总部(2) 与外部合作部(4)：一次 join 出多行，用来验证权限体只聚合成一个对象、两个部门都装得进来
INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`, `create_time`, `update_time`)
SELECT 5, 2, 4, 0, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT IGNORE INTO `sys_user_role` (`id`, `user_id`, `role_id`, `create_time`, `update_time`)
SELECT 1, 1, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- ----------------------------
-- Records of testauth_annotation_business
-- ----------------------------
INSERT IGNORE INTO `testauth_annotation_business` (`id`, `name`, `description`, `create_time`, `update_time`, `is_deleted`)
SELECT 1, '可通过超级管理员1', '超级管理员有权限', '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `testauth_annotation_business` (`id`, `name`, `description`, `create_time`, `update_time`, `is_deleted`)
SELECT 2, '可通过超级管理员2', '超级管理员有权限', '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `testauth_annotation_business` (`id`, `name`, `description`, `create_time`, `update_time`, `is_deleted`)
SELECT 3, '不可通过超级管理员', '超级管理员没有权限，也就是说没有对应权限的不展示到页面', '2024-08-01 00:00:00', NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- 插入一条示例数据，超级管理员可管理、可修改、可预约的会议室
INSERT IGNORE INTO `meeting_room` (`id`, `name`, `user_count`, `place`, `remark`, `is_video`, `is_projector`, `is_phone`, `create_time`, `update_time`)
SELECT 1, '1103会议室', 32, '11楼', '大会议室，开会使用', 1, 1, 1, '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`, `create_time`, `update_time`)
SELECT 7, 'meeting_room', 1, 'edit_info', 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`, `create_time`, `update_time`)
SELECT 8, 'meeting_room', 1, 'approve', 'ROLE__1', 'ROLE__超级管理员', '2024-08-01 00:00:00', NULL
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');

-- 组末记录种子组
INSERT IGNORE INTO `seed_state` (`id`, `seed_key`, `create_time`, `update_time`)
SELECT 1, 'auth-rbac-demo-v1', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-demo-v1');
