-- 容器首次启动时自动执行:确保库存在并使用 utf8mb4
-- 表结构由应用内的 Flyway(db/migration)统一管理,实现数据库版本化演进
CREATE DATABASE IF NOT EXISTS `java_pro`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
