-- 示例种子数据：MySQL 8 专用
-- 依赖执行顺序：relation/dict/dict.sql -> relation/auth-rbac/auth-rbac.sql
--             -> relation/login-security/spring-session-mysql.sql -> 本目录 schema.sql -> 本文件
-- 整份种子归入一个 seed_state 种子组 `auth-rbac-security-demo-v1`：
-- 首次执行时写入全部固定主键数据并在组末记录 seed_key；重复执行时整组跳过。
-- 人工删除或修改的种子行不会在重跑时复活或覆盖。

-- ============================================================
-- 1. 角色与部门
--    部门树：1 根部门 -> 2 总部 -> 3 研发部；4 外部合作部是另一棵根。
--    部门继承演示靠这条层级：subordinate 在 3（总部的子部门），admin2 在 2（总部自己），
--    outsider 在 4（与总部无层级关系）。
-- ============================================================
INSERT IGNORE INTO `sys_role` (`id`, `name`)
SELECT 1, '超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_dept` (`id`, `name`, `parent_id`)
SELECT 1, '根部门', 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_dept` (`id`, `name`, `parent_id`)
SELECT 2, '总部', 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_dept` (`id`, `name`, `parent_id`)
SELECT 3, '研发部', 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_dept` (`id`, `name`, `parent_id`)
SELECT 4, '外部合作部', 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- ============================================================
-- 2. 演示账号
--    admin=超级管理员(角色 1)，admin2 无角色且同时挂总部与外部合作部，
--    subordinate 无角色，outsider 无角色。四个账号密码统一 123456（bcrypt）。
--    固定主键 1..4：admin2 的 id 必须为 2（测试断言依赖）。
-- ============================================================
INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `gender`)
SELECT 1, '系统用户', '系统用户', 'admin', 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `gender`)
SELECT 2, '系统用户2', '系统用户2', 'admin2', 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `gender`)
SELECT 3, '下级部门用户', '下级部门用户', 'subordinate', 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user` (`id`, `name`, `nick_name`, `username`, `gender`)
SELECT 4, '外部协作用户', '外部协作用户', 'outsider', 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_user_credential` (`id`, `user_id`, `password`, `enabled`)
SELECT 1, 1, '{bcrypt}$2a$10$uCJpehGeWfvENTq.6LVrquPrGhZ9/QJXHmXmkNlu9cvnevFra1YdW', 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user_credential` (`id`, `user_id`, `password`, `enabled`)
SELECT 2, 2, '{bcrypt}$2a$10$uCJpehGeWfvENTq.6LVrquPrGhZ9/QJXHmXmkNlu9cvnevFra1YdW', 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user_credential` (`id`, `user_id`, `password`, `enabled`)
SELECT 3, 3, '{bcrypt}$2a$10$uCJpehGeWfvENTq.6LVrquPrGhZ9/QJXHmXmkNlu9cvnevFra1YdW', 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user_credential` (`id`, `user_id`, `password`, `enabled`)
SELECT 4, 4, '{bcrypt}$2a$10$uCJpehGeWfvENTq.6LVrquPrGhZ9/QJXHmXmkNlu9cvnevFra1YdW', 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`)
SELECT 1, 1, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`)
SELECT 2, 2, 2, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`)
SELECT 3, 2, 4, 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`)
SELECT 4, 3, 3, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_user_dept` (`id`, `user_id`, `dept_id`, `is_primary`)
SELECT 5, 4, 4, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_user_role` (`id`, `user_id`, `role_id`)
SELECT 1, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- ============================================================
-- 3. 业务数据与权限槽位
--    testrange：admin 可见 id=1 这一行；testedit：admin 可操作 id=1。
--    另外两行业务数据故意不授权，用来让“允许但 0 行”与“只有部分行”可区分。
-- ============================================================
INSERT IGNORE INTO `security_sample_business` (`id`, `name`, `description`, `create_time`, `is_deleted`)
SELECT 1, '可通过超级管理员1', '超级管理员有权限', '2024-08-01 00:00:00', 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `security_sample_business` (`id`, `name`, `description`, `create_time`, `is_deleted`)
SELECT 2, '可通过超级管理员2', '超级管理员有权限', '2024-08-01 00:00:00', 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `security_sample_business` (`id`, `name`, `description`, `create_time`, `is_deleted`)
SELECT 3, '不可通过超级管理员', '超级管理员没有权限', '2024-08-01 00:00:00', 0
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`)
SELECT 1, 'testrange', 1, 'unified', 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`)
SELECT 2, 'testedit', 1, 'unified', 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- ============================================================
-- 4. 菜单行与授权
--    /test/checkMenu 用 auth_type=2，继承父菜单 /test 的 ROLE__1；
--    /test/checkMenuNone 用 auth_type=1 且不授权，作为菜单拒绝的反例；
--    /deptInherit/rooms 必须用 auth_type=1 并直接挂 RELATIONDEPT__2，
--    否则会被菜单注册器按“非根行”改成继承父菜单，部门继承演示就失效了。
-- ============================================================
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825772501489168384, '/test', '测试', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825772501489168385, '/test/checkMenu', '测试>测试菜单控制', 1825772501489168384, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825772501489168386, '/test/checkMenuNone', '测试>测试菜单控制无权限', 1825772501489168384, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 9100000000000000001, '/deptInherit', '部门继承演示', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 9100000000000000002, '/deptInherit/rooms', '部门继承演示>总部下级可见', 9100000000000000001, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 1, 1825772501489168384, 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 2, 9100000000000000002, 'RELATIONDEPT__2', 'RELATIONDEPT__总部'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- ============================================================
-- 5. 前端路由菜单（sys_menu_route）
--    本示例只挂不依赖后端数据的页面：首页、文档、组件示例下各页。
--    api_id 全部留空：api_id 为 null 时任何登录人都能看到路由。
--    ID 用 20xx 小区段，避免超过 2^53 后在 JSON number 中精度丢失。
-- ============================================================
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2001, '首页', 0, '/home', NULL, 'home', '{"affix": true, "externalLinkUrl": null, "isExternalLinks": false}', 'el-icon-s-home', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2002, '文档', 0, '/docs', NULL, 'docs', NULL, 'el-icon-s-order', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2003, '组件例子', 0, '/demo', '/demo/filtering', 'layout/publics', NULL, 'el-icon-star-on', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2004, '筛选组件', 2003, '/demo/filtering', NULL, 'demo/filtering/index', NULL, 'el-icon-s-marketing', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2005, '筛选组件详情', 2003, '/demo/filtering-details', NULL, 'demo/filtering/component/details', '{"hidden": true}', 'el-icon-s-marketing', 1, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2006, 'v-charts 图表', 2003, '/demo/v-charts', NULL, 'demo/vCharts/index', NULL, 'el-icon-data-analysis', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2007, '仿电视开关机', 2003, '/demo/tVSwitch', NULL, 'demo/tVSwitch/index', NULL, 'el-icon-s-platform', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2008, '富文本编辑器', 2003, '/demo/mavonEditor', NULL, 'demo/mavonEditor/index', NULL, 'el-icon-edit-outline', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2009, '论坛评价', 2003, '/demo/comment', NULL, 'demo/comment/index', NULL, 'el-icon-chat-line-square', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2010, 'Tree 树形控件', 2003, '/demo/treeControl', NULL, 'demo/treeControl/index', NULL, 'el-icon-finished', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2011, '大数据可视化', 2003, 'externalLinkUrl', NULL, 'demo/bigData', '{"isExternalLinks": true, "externalLinkUrl": "/big-data", "externalLinkType": "open"}', 'el-icon-s-data', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2012, '个人中心', 0, '/profile', NULL, 'profile', '{"hidden": true}', 'el-icon-user', 1, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- ============================================================
-- 6. 组织机构接口的菜单行与授权（/rbac/*）
--    父行 auth_type=1 绑 ROLE__1，子行 auth_type=2 继承父行。
-- ============================================================
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750979, '/rbac/dept', '部门管理', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750980, '/rbac/dept/add', '部门管理>添加部门', 1818496367898750979, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750981, '/rbac/dept/delete', '部门管理>删除部门', 1818496367898750979, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750982, '/rbac/dept/list', '部门管理>部门列表', 1818496367898750979, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750983, '/rbac/dept/page', '部门管理>部门分页', 1818496367898750979, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750984, '/rbac/dept/update', '部门管理>修改部门', 1818496367898750979, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750985, '/rbac/role', '角色管理', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750986, '/rbac/role/add', '角色管理>添加角色', 1818496367898750985, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750987, '/rbac/role/delete', '角色管理>删除角色', 1818496367898750985, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750988, '/rbac/role/list', '角色管理>角色列表', 1818496367898750985, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750989, '/rbac/role/page', '角色管理>角色分页', 1818496367898750985, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750990, '/rbac/role/update', '角色管理>修改角色', 1818496367898750985, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750991, '/rbac/user', '用户相关', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750992, '/rbac/user/add', '用户相关>新增', 1818496367898750991, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750993, '/rbac/user/delete', '用户相关>删除用户', 1818496367898750991, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750994, '/rbac/user/list', '用户相关>用户列表', 1818496367898750991, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750995, '/rbac/user/page', '用户相关>分页', 1818496367898750991, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1818496367898750996, '/rbac/user/update', '用户相关>更新', 1818496367898750991, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 3, 1818496367898750979, 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 4, 1818496367898750985, 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 5, 1818496367898750991, 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- ============================================================
-- 7. 会议管理与授权（meetingRoom / meetingRoomApprove）
--    business_function=meeting_room，operate 为 edit_info 与 approve。
-- ============================================================
INSERT IGNORE INTO `security_sample_meeting_room` (`id`, `name`, `user_count`, `place`, `remark`, `is_video`, `is_projector`, `is_phone`)
SELECT 1, '1103会议室', 32, '11楼', '大会议室，开会使用', 1, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`)
SELECT 3, 'meeting_room', 1, 'edit_info', 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_auth_data` (`id`, `business_function`, `data_id`, `operate`, `authority`, `description`)
SELECT 4, 'meeting_room', 1, 'approve', 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825734851692703744, '/meetingRoom', '会议室信息管理', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825734851692703745, '/meetingRoom/page', '会议室信息管理>分页查询可编辑会议室', 1825734851692703744, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825734851692703746, '/meetingRoom/updateById', '会议室信息管理>修改会议室', 1825734851692703744, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825734851692703749, '/meetingRoomApprove', '会议室预约', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825734851692703750, '/meetingRoomApprove/page', '会议室预约>分页查询可预约列表', 1825734851692703749, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 1825734851692703751, '/meetingRoomApprove/approve', '会议室预约>预约会议室', 1825734851692703749, 2
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 6, 1825734851692703744, 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 7, 1825734851692703749, 'ROLE__1', 'ROLE__超级管理员'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- 对应的侧边路由菜单
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2013, '会议管理', 0, '/meeting', '/meeting/room-info', 'layout/publics', NULL, 'el-icon-tickets', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2014, '会议室基本信息管理', 2013, '/meeting/room-info', NULL, 'meeting/MeetingRoomInfo', NULL, 'el-icon-tickets', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2015, '会议室预约', 2013, '/meeting/room-approve', NULL, 'meeting/MeetingRoomApprove', NULL, 'el-icon-tickets', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- 组末记录种子组
INSERT IGNORE INTO `seed_state` (`id`, `seed_key`, `create_time`, `update_time`)
SELECT 1, 'auth-rbac-security-demo-v1', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-demo-v1');

-- ============================================================
-- 8. 前端模板联调菜单种子（kewen-web-admin）
--    使用独立种子组，保证已有库再次初始化时可增量补齐；不修改旧组。
--    路由菜单 component 对齐 kewen-web-admin/src/views 既有视图；
--    接口菜单根行使用固定安全 ID，启动器跳过已存在路径，
--    新登记的方法子路径会挂到根行下并默认“基于父权限”继承 ROLE__1。
-- ============================================================
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 190001, '/menu/route', '菜单路由相关接口', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 190002, '/menu/api', '菜单路径相关接口', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2016, '组织机构管理', 0, '/organization', '/organization/user', 'layout/publics', NULL, 'el-icon-s-help', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2017, '部门管理', 2016, '/organization/dept', NULL, 'organization/Dept', NULL, 'el-icon-s-platform', 0, 1818496367898750979, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2018, '用户管理', 2016, '/organization/user', NULL, 'organization/User', NULL, 'el-icon-s-platform', 0, 1818496367898750991, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2019, '角色管理', 2016, '/organization/role', NULL, 'organization/Role', NULL, 'el-icon-s-custom', 0, 1818496367898750985, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2020, '菜单路由', 0, '/menu-route', '/route', 'layout/publics', NULL, 'el-icon-s-data', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
-- 路由菜单的 api_id 按 path 关联实际根行，兼容已有库中应用自动登记的雪花 ID 根行
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2021, '路由菜单管理', 2020, '/route', NULL, 'menu/RouteMenu', NULL, 'el-icon-s-operation', 0, m.id, 1
FROM `sys_menu_api` m
WHERE m.path = '/menu/route'
  AND NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2022, 'API菜单管理', 2020, '/api', NULL, 'menu/ApiMenu', NULL, 'el-icon-s-operation', 0, m.id, 1
FROM `sys_menu_api` m
WHERE m.path = '/menu/api'
  AND NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2023, '权限框架测试', 0, '/test', '/test/datarange', 'layout/publics', NULL, 'el-icon-tickets', 0, 1825772501489168384, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2024, '@DataRange权限范围', 2023, '/test/datarange', NULL, 'test/DataRange', NULL, 'el-icon-tickets', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2025, '@AuthMenu权限列表', 2023, '/test/authmenu', NULL, 'test/AuthMenu', NULL, 'el-icon-tickets', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2026, '@AuthCheckDataOperation数据编辑', 2023, '/test/authdataoperation', NULL, 'test/AuthCheckDataOperation', NULL, 'el-icon-tickets', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2027, '表单页', 0, '/forms', '/forms/basic-form', 'layout/publics', NULL, 'el-icon-notebook-2', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2028, '基础表单', 2027, '/forms/basic-form', NULL, 'forms/basicForm/index', NULL, 'el-icon-cloudy', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2029, '分步表单', 2027, '/forms/step-form', NULL, 'forms/stepForm/index', NULL, 'el-icon-partly-cloudy', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2030, '高级表单', 2027, '/forms/advanced-form', NULL, 'forms/advancedForm/index', NULL, 'el-icon-cloudy-and-sunny', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2031, '工具类集成', 0, '/tools', NULL, 'tools', NULL, 'el-icon-setting', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2032, '天地图', 2003, '/demo/tianditu', NULL, 'demo/tianditu/index', NULL, 'el-icon-location-information', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2033, '表格', 2003, '/demo/table', NULL, 'demo/table/index', NULL, 'el-icon-tickets', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2034, '瀑布流', 2003, '/demo/waterfall', NULL, 'demo/waterfall/index', NULL, 'el-icon-reading', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');

-- 授权按 path 关联实际根行：新库是本组写入的固定 ID 行，已有库可能是应用此前自动登记的雪花 ID 行
INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 8, m.id, 'ROLE__1', 'ROLE__超级管理员'
FROM `sys_menu_api` m
WHERE m.path = '/menu/route'
  AND NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1')
  AND NOT EXISTS (SELECT 1 FROM `sys_auth_menu` a WHERE a.api_id = m.id AND a.authority = 'ROLE__1');
INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 9, m.id, 'ROLE__1', 'ROLE__超级管理员'
FROM `sys_menu_api` m
WHERE m.path = '/menu/api'
  AND NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1')
  AND NOT EXISTS (SELECT 1 FROM `sys_auth_menu` a WHERE a.api_id = m.id AND a.authority = 'ROLE__1');

-- 组末记录种子组
INSERT IGNORE INTO `seed_state` (`id`, `seed_key`, `create_time`, `update_time`)
SELECT 2, 'auth-rbac-security-web-menu-v1', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-v1');

-- ============================================================
-- 9. 数据字典联调种子（kewen-web-admin）
--    使用独立种子组，已有库重复初始化时可增量补齐；
--    /rbac/dict 根行若已由应用启动自动登记，则按 path 复用其实际 ID。
-- ============================================================
INSERT IGNORE INTO `sys_menu_api` (`id`, `path`, `name`, `parent_id`, `auth_type`)
SELECT 190003, '/rbac/dict', '数据字典', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');

INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2035, '数据字典', 2016, '/organization/dict', NULL, 'organization/Dict', NULL, 'el-icon-notebook-2', 0, m.id, 1
FROM `sys_menu_api` m
WHERE m.path = '/rbac/dict'
  AND NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1')
  AND NOT EXISTS (SELECT 1 FROM `sys_menu_route` r WHERE r.path = '/organization/dict' OR r.id = 2035);

INSERT IGNORE INTO `sys_auth_menu` (`id`, `api_id`, `authority`, `description`)
SELECT 10, m.id, 'ROLE__1', 'ROLE__超级管理员'
FROM `sys_menu_api` m
WHERE m.path = '/rbac/dict'
  AND NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1')
  AND NOT EXISTS (SELECT 1 FROM `sys_auth_menu` a WHERE a.api_id = m.id AND a.authority = 'ROLE__1');

-- 示例字典定义：USER（工号/职级）、DEPT（成本中心）、ROLE（角色级别）
INSERT IGNORE INTO `sys_dict_define` (`id`, `type`, `code`, `name`, `value_type`, `max_length`, `storage_encrypted`, `remark`)
SELECT 1, 'USER', 'employee_no', '工号', 'TEXT', 512, 0, '员工编号'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');
INSERT IGNORE INTO `sys_dict_define` (`id`, `type`, `code`, `name`, `value_type`, `max_length`, `storage_encrypted`, `remark`)
SELECT 2, 'USER', 'level', '职级', 'TEXT', 512, 0, '用户职级'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');
INSERT IGNORE INTO `sys_dict_define` (`id`, `type`, `code`, `name`, `value_type`, `max_length`, `storage_encrypted`, `remark`)
SELECT 3, 'DEPT', 'cost_center', '成本中心', 'TEXT', 512, 0, '部门成本中心编码'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');
INSERT IGNORE INTO `sys_dict_define` (`id`, `type`, `code`, `name`, `value_type`, `max_length`, `storage_encrypted`, `remark`)
SELECT 4, 'ROLE', 'role_level', '角色级别', 'TEXT', 512, 0, '角色级别标识'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');

-- 示例字典值：admin(id=1)、总部部门(id=1)、超级管理员角色(id=1)
INSERT IGNORE INTO `sys_dict_value` (`id`, `dict_id`, `target_id`, `target_value`)
SELECT 1, 1, 1, 'A001'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');
INSERT IGNORE INTO `sys_dict_value` (`id`, `dict_id`, `target_id`, `target_value`)
SELECT 2, 2, 1, 'P5'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');
INSERT IGNORE INTO `sys_dict_value` (`id`, `dict_id`, `target_id`, `target_value`)
SELECT 3, 3, 1, 'CC-001'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');
INSERT IGNORE INTO `sys_dict_value` (`id`, `dict_id`, `target_id`, `target_value`)
SELECT 4, 4, 1, 'L1'
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');

-- 组末记录种子组
INSERT IGNORE INTO `seed_state` (`id`, `seed_key`, `create_time`, `update_time`)
SELECT 3, 'auth-rbac-security-dict-menu-v1', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-dict-menu-v1');

-- ============================================================
-- 10. 前端模板菜单分组调整（kewen-web-admin）
--     独立种子组，新库与已有库执行后得到一致菜单结构：
--     顶层顺序为 首页、组织机构管理、菜单路由、数据字典、其它；
--     文档、组件例子、会议管理、权限框架测试、表单页、工具类集成归入末尾的“其它”。
--     顺序由 sys_menu_route.id 升序决定：2001 < 2016 < 2020 < 2035 < 2036。
-- ============================================================
INSERT IGNORE INTO `sys_menu_route` (`id`, `name`, `parent_id`, `path`, `redirect`, `component`, `meta`, `icon`, `hidden`, `api_id`, `type`)
SELECT 2036, '其它', 0, '/other', '/docs', 'layout/publics', NULL, 'el-icon-s-platform', 0, NULL, 1
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-other-v1');

UPDATE `sys_menu_route`
SET `parent_id` = 2036
WHERE `id` IN (2002, 2003, 2013, 2023, 2027, 2031)
  AND NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-other-v1');

UPDATE `sys_menu_route`
SET `parent_id` = 0
WHERE `id` = 2035
  AND NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-other-v1');

INSERT IGNORE INTO `seed_state` (`id`, `seed_key`, `create_time`, `update_time`)
SELECT 4, 'auth-rbac-security-web-menu-other-v1', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `seed_state` WHERE `seed_key` = 'auth-rbac-security-web-menu-other-v1');
