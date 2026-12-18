-- 整合服务使用 pgvector 存储 AI 检索向量。初始化脚本在首次创建数据库时运行。
CREATE EXTENSION IF NOT EXISTS vector;
