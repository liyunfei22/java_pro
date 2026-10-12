-- ================================================================
-- V1: 系统管理模块初始化(RBAC 五表 + 部门/字典/操作日志)
-- Flyway 会在应用启动时自动执行,并在 flyway_schema_history 记录版本
-- ================================================================
SET NAMES utf8mb4;

-- ----------------------------
-- 部门表
-- ----------------------------
CREATE TABLE sys_dept (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '父部门ID',
    dept_name   VARCHAR(50)  NOT NULL COMMENT '部门名称',
    order_num   INT          NOT NULL DEFAULT 0 COMMENT '显示顺序',
    status      CHAR(1)      NOT NULL DEFAULT '0' COMMENT '状态(0正常 1停用)',
    del_flag    TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标志(0存在 1删除)',
    create_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '创建者',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '更新者',
    update_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB AUTO_INCREMENT = 200 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '部门表';

-- ----------------------------
-- 用户表
-- ----------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    dept_id     BIGINT       NULL COMMENT '部门ID',
    username    VARCHAR(30)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL DEFAULT '' COMMENT '密码(BCrypt)',
    nickname    VARCHAR(30)  NOT NULL DEFAULT '' COMMENT '用户昵称',
    email       VARCHAR(50)  NULL COMMENT '邮箱',
    phone       VARCHAR(20)  NULL COMMENT '手机号',
    avatar      VARCHAR(255) NULL COMMENT '头像地址',
    status      CHAR(1)      NOT NULL DEFAULT '0' COMMENT '状态(0正常 1停用)',
    del_flag    TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标志(0存在 1删除)',
    create_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '创建者',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '更新者',
    update_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark      VARCHAR(500) NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB AUTO_INCREMENT = 100 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表';

-- ----------------------------
-- 角色表
-- ----------------------------
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    role_key    VARCHAR(100) NOT NULL COMMENT '角色标识',
    order_num   INT          NOT NULL DEFAULT 0 COMMENT '显示顺序',
    status      CHAR(1)      NOT NULL DEFAULT '0' COMMENT '状态(0正常 1停用)',
    del_flag    TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标志(0存在 1删除)',
    create_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '创建者',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '更新者',
    update_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark      VARCHAR(500) NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE = InnoDB AUTO_INCREMENT = 100 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色表';

-- ----------------------------
-- 菜单权限表(M目录 C页面 F按钮)
-- ----------------------------
CREATE TABLE sys_menu (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '父菜单ID',
    menu_name   VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    menu_type   CHAR(1)      NOT NULL COMMENT '类型(M目录 C菜单 F按钮)',
    path        VARCHAR(200) NULL DEFAULT '' COMMENT '路由地址',
    component   VARCHAR(255) NULL COMMENT '前端组件路径',
    perms       VARCHAR(100) NULL COMMENT '权限标识',
    icon        VARCHAR(50)  NULL DEFAULT '#' COMMENT '图标',
    order_num   INT          NOT NULL DEFAULT 0 COMMENT '显示顺序',
    visible     CHAR(1)      NOT NULL DEFAULT '0' COMMENT '显示状态(0显示 1隐藏)',
    status      CHAR(1)      NOT NULL DEFAULT '0' COMMENT '状态(0正常 1停用)',
    del_flag    TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标志(0存在 1删除)',
    create_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '创建者',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '更新者',
    update_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB AUTO_INCREMENT = 2000 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜单权限表';

-- ----------------------------
-- 用户-角色关联表
-- ----------------------------
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色关联表';

-- ----------------------------
-- 角色-菜单关联表
-- ----------------------------
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色菜单关联表';

-- ----------------------------
-- 字典类型表
-- ----------------------------
CREATE TABLE sys_dict_type (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '字典ID',
    dict_name   VARCHAR(100) NOT NULL COMMENT '字典名称',
    dict_type   VARCHAR(100) NOT NULL COMMENT '字典类型',
    status      CHAR(1)      NOT NULL DEFAULT '0' COMMENT '状态(0正常 1停用)',
    del_flag    TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标志(0存在 1删除)',
    create_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '创建者',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '更新者',
    update_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark      VARCHAR(500) NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dict_type (dict_type)
) ENGINE = InnoDB AUTO_INCREMENT = 100 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '字典类型表';

-- ----------------------------
-- 字典数据表
-- ----------------------------
CREATE TABLE sys_dict_data (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '字典数据ID',
    dict_type   VARCHAR(100) NOT NULL COMMENT '字典类型',
    dict_label  VARCHAR(100) NOT NULL COMMENT '字典标签',
    dict_value  VARCHAR(100) NOT NULL COMMENT '字典键值',
    order_num   INT          NOT NULL DEFAULT 0 COMMENT '显示顺序',
    status      CHAR(1)      NOT NULL DEFAULT '0' COMMENT '状态(0正常 1停用)',
    del_flag    TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标志(0存在 1删除)',
    create_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '创建者',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(30)  NULL DEFAULT '' COMMENT '更新者',
    update_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark      VARCHAR(500) NULL COMMENT '备注',
    PRIMARY KEY (id),
    KEY idx_dict_type (dict_type)
) ENGINE = InnoDB AUTO_INCREMENT = 100 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '字典数据表';

-- ----------------------------
-- 操作日志表(只增不改,无逻辑删除)
-- ----------------------------
CREATE TABLE sys_oper_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    module         VARCHAR(50)  NULL COMMENT '操作模块',
    description    VARCHAR(200) NULL COMMENT '操作描述',
    request_method VARCHAR(10)  NULL COMMENT '请求方式',
    request_uri    VARCHAR(255) NULL COMMENT '请求URI',
    oper_name      VARCHAR(30)  NULL COMMENT '操作人',
    oper_ip        VARCHAR(50)  NULL COMMENT '操作IP',
    oper_param     TEXT         NULL COMMENT '请求参数(已脱敏)',
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '状态(0成功 1失败)',
    error_msg      TEXT         NULL COMMENT '错误消息',
    cost_ms        BIGINT       NULL COMMENT '耗时(毫秒)',
    create_time    DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_module (module),
    KEY idx_oper_name (oper_name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '操作日志表';

-- ================================================================
-- 种子数据
-- ================================================================

-- 部门
INSERT INTO sys_dept (id, parent_id, dept_name, order_num, status, create_by, create_time) VALUES
(100, 0,   'JavaPro科技', 0, '0', 'admin', NOW()),
(101, 100, '研发中心',     1, '0', 'admin', NOW()),
(102, 100, '市场部',       2, '0', 'admin', NOW()),
(103, 101, '后端组',       1, '0', 'admin', NOW()),
(104, 101, '前端组',       2, '0', 'admin', NOW()),
(105, 101, '测试组',       3, '0', 'admin', NOW());

-- 用户:admin/admin123(超管),demo/123456(只读演示)
INSERT INTO sys_user (id, dept_id, username, password, nickname, email, phone, status, create_by, create_time, remark) VALUES
(1, 103, 'admin', '$2a$10$VaITPA8.ovZbxlX2owpsguSp.u8cJHAhU2obhEt59NU0vLlN62vzq', '超级管理员', 'admin@javapro.com', '15888888888', '0', 'admin', NOW(), '系统内置管理员,不可删除'),
(2, 105, 'demo',  '$2a$10$hEB9GUwXRq3CHDTPH6l71uubmreO9DqILuaT9FN/itPJ/mOvwiVcS', '演示用户',   'demo@javapro.com',  '15666666666', '0', 'admin', NOW(), '只读演示账号,用于验证 RBAC 拦截');

-- 角色
INSERT INTO sys_role (id, role_name, role_key, order_num, status, create_by, create_time, remark) VALUES
(1, '超级管理员', 'admin',  1, '0', 'admin', NOW(), '拥有全部权限(代码中直接装载全部权限标识)'),
(2, '只读用户',   'common', 2, '0', 'admin', NOW(), '仅各模块查询权限,用于验证按钮级权限拦截');

-- 用户-角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2);

-- 菜单权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, visible, status, create_by, create_time) VALUES
-- 系统管理(目录)
(1,    0,   '系统管理', 'M', 'system',  NULL,                 NULL,                  'system',     1, '0', '0', 'admin', NOW()),
-- 用户管理(页面)
(100,  1,   '用户管理', 'C', 'user',    'system/user/index',  NULL,                  'user',       1, '0', '0', 'admin', NOW()),
(1001, 100, '用户查询', 'F', NULL,      NULL,                 'system:user:list',    '#',          1, '0', '0', 'admin', NOW()),
(1002, 100, '用户详情', 'F', NULL,      NULL,                 'system:user:query',   '#',          2, '0', '0', 'admin', NOW()),
(1003, 100, '用户新增', 'F', NULL,      NULL,                 'system:user:add',     '#',          3, '0', '0', 'admin', NOW()),
(1004, 100, '用户修改', 'F', NULL,      NULL,                 'system:user:edit',    '#',          4, '0', '0', 'admin', NOW()),
(1005, 100, '用户删除', 'F', NULL,      NULL,                 'system:user:remove',  '#',          5, '0', '0', 'admin', NOW()),
(1006, 100, '重置密码', 'F', NULL,      NULL,                 'system:user:resetPwd','#',          6, '0', '0', 'admin', NOW()),
(1007, 100, '强制下线', 'F', NULL,      NULL,                 'system:user:kick',    '#',          7, '0', '0', 'admin', NOW()),
-- 角色管理
(101,  1,   '角色管理', 'C', 'role',    'system/role/index',  NULL,                  'peoples',    2, '0', '0', 'admin', NOW()),
(1011, 101, '角色查询', 'F', NULL,      NULL,                 'system:role:list',    '#',          1, '0', '0', 'admin', NOW()),
(1012, 101, '角色详情', 'F', NULL,      NULL,                 'system:role:query',   '#',          2, '0', '0', 'admin', NOW()),
(1013, 101, '角色新增', 'F', NULL,      NULL,                 'system:role:add',     '#',          3, '0', '0', 'admin', NOW()),
(1014, 101, '角色修改', 'F', NULL,      NULL,                 'system:role:edit',    '#',          4, '0', '0', 'admin', NOW()),
(1015, 101, '角色删除', 'F', NULL,      NULL,                 'system:role:remove',  '#',          5, '0', '0', 'admin', NOW()),
-- 菜单管理
(102,  1,   '菜单管理', 'C', 'menu',    'system/menu/index',  NULL,                  'tree-table', 3, '0', '0', 'admin', NOW()),
(1021, 102, '菜单查询', 'F', NULL,      NULL,                 'system:menu:list',    '#',          1, '0', '0', 'admin', NOW()),
(1022, 102, '菜单详情', 'F', NULL,      NULL,                 'system:menu:query',   '#',          2, '0', '0', 'admin', NOW()),
(1023, 102, '菜单新增', 'F', NULL,      NULL,                 'system:menu:add',     '#',          3, '0', '0', 'admin', NOW()),
(1024, 102, '菜单修改', 'F', NULL,      NULL,                 'system:menu:edit',    '#',          4, '0', '0', 'admin', NOW()),
(1025, 102, '菜单删除', 'F', NULL,      NULL,                 'system:menu:remove',  '#',          5, '0', '0', 'admin', NOW()),
-- 部门管理
(103,  1,   '部门管理', 'C', 'dept',    'system/dept/index',  NULL,                  'tree',       4, '0', '0', 'admin', NOW()),
(1031, 103, '部门查询', 'F', NULL,      NULL,                 'system:dept:list',    '#',          1, '0', '0', 'admin', NOW()),
(1032, 103, '部门详情', 'F', NULL,      NULL,                 'system:dept:query',   '#',          2, '0', '0', 'admin', NOW()),
(1033, 103, '部门新增', 'F', NULL,      NULL,                 'system:dept:add',     '#',          3, '0', '0', 'admin', NOW()),
(1034, 103, '部门修改', 'F', NULL,      NULL,                 'system:dept:edit',    '#',          4, '0', '0', 'admin', NOW()),
(1035, 103, '部门删除', 'F', NULL,      NULL,                 'system:dept:remove',  '#',          5, '0', '0', 'admin', NOW()),
-- 字典管理
(104,  1,   '字典管理', 'C', 'dict',    'system/dict/index',  NULL,                  'dict',       5, '0', '0', 'admin', NOW()),
(1041, 104, '字典查询', 'F', NULL,      NULL,                 'system:dict:list',    '#',          1, '0', '0', 'admin', NOW()),
(1042, 104, '字典详情', 'F', NULL,      NULL,                 'system:dict:query',   '#',          2, '0', '0', 'admin', NOW()),
(1043, 104, '字典新增', 'F', NULL,      NULL,                 'system:dict:add',     '#',          3, '0', '0', 'admin', NOW()),
(1044, 104, '字典修改', 'F', NULL,      NULL,                 'system:dict:edit',    '#',          4, '0', '0', 'admin', NOW()),
(1045, 104, '字典删除', 'F', NULL,      NULL,                 'system:dict:remove',  '#',          5, '0', '0', 'admin', NOW()),
-- 操作日志
(105,  1,   '操作日志', 'C', 'operlog', 'system/operlog/index', NULL,                'log',        6, '0', '0', 'admin', NOW()),
(1051, 105, '日志查询', 'F', NULL,      NULL,                 'system:operlog:list',  '#',          1, '0', '0', 'admin', NOW()),
(1052, 105, '日志删除', 'F', NULL,      NULL,                 'system:operlog:remove','#',          2, '0', '0', 'admin', NOW());

-- 超管角色:全部菜单(演示完整授权;代码层面对 admin 角色恒加载全部权限)
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 只读角色:各模块仅"查询/详情"权限(新增/修改/删除会被 403 拦截,用于验证 RBAC)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 100), (2, 1001), (2, 1002),
(2, 101), (2, 1011), (2, 1012),
(2, 102), (2, 1021), (2, 1022),
(2, 103), (2, 1031), (2, 1032),
(2, 104), (2, 1041), (2, 1042),
(2, 105), (2, 1051);

-- 字典类型
INSERT INTO sys_dict_type (id, dict_name, dict_type, status, create_by, create_time, remark) VALUES
(1, '系统状态', 'sys_normal_disable', '0', 'admin', NOW(), '通用启停状态'),
(2, '用户性别', 'sys_user_sex',       '0', 'admin', NOW(), '用户性别列表');

-- 字典数据
INSERT INTO sys_dict_data (id, dict_type, dict_label, dict_value, order_num, status, create_by, create_time) VALUES
(1, 'sys_normal_disable', '正常', '0', 1, '0', 'admin', NOW()),
(2, 'sys_normal_disable', '停用', '1', 2, '0', 'admin', NOW()),
(3, 'sys_user_sex',       '男',   '0', 1, '0', 'admin', NOW()),
(4, 'sys_user_sex',       '女',   '1', 2, '0', 'admin', NOW()),
(5, 'sys_user_sex',       '未知', '2', 3, '0', 'admin', NOW());
