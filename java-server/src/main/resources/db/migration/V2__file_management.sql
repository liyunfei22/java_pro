-- ================================================================
-- V2: 文件管理(MinIO 对象存储元数据 + 菜单权限)
-- ================================================================
SET NAMES utf8mb4;

-- 文件元数据表(文件本体存于 MinIO,这里只存索引)
CREATE TABLE sys_file (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '文件ID',
    file_name    VARCHAR(255) NOT NULL COMMENT '原始文件名',
    object_key   VARCHAR(500) NOT NULL COMMENT '对象存储键(存储路径)',
    bucket_name  VARCHAR(100) NOT NULL COMMENT '存储桶',
    file_size    BIGINT       NOT NULL DEFAULT 0 COMMENT '文件大小(字节)',
    content_type VARCHAR(100) NULL COMMENT 'MIME 类型',
    del_flag     TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标志(0存在 1删除)',
    create_by    VARCHAR(30)  NULL DEFAULT '' COMMENT '创建者',
    create_time  DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by    VARCHAR(30)  NULL DEFAULT '' COMMENT '更新者',
    update_time  DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_create_by (create_by)
) ENGINE = InnoDB AUTO_INCREMENT = 100 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文件表';

-- 文件管理菜单与按钮权限
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, visible, status, create_by, create_time) VALUES
(106,   1,   '文件管理', 'C', 'file', 'system/file/index', NULL,                 'upload', 7, '0', '0', 'admin', NOW()),
(1061,  106, '文件列表', 'F', NULL,   NULL,                 'system:file:list',   '#',      1, '0', '0', 'admin', NOW()),
(1062,  106, '文件详情', 'F', NULL,   NULL,                 'system:file:query',  '#',      2, '0', '0', 'admin', NOW()),
(1063,  106, '文件上传', 'F', NULL,   NULL,                 'system:file:add',    '#',      3, '0', '0', 'admin', NOW()),
(1064,  106, '文件删除', 'F', NULL,   NULL,                 'system:file:remove', '#',      4, '0', '0', 'admin', NOW());

-- 超管角色补齐新菜单授权
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE id IN (106, 1061, 1062, 1063, 1064);

-- 只读角色:文件模块仅查询
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 106), (2, 1061), (2, 1062);
