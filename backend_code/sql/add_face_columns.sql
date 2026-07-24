-- 为人脸识别功能添加字段
ALTER TABLE `oa_user` 
ADD COLUMN `has_face` tinyint(1) DEFAULT 0 COMMENT '是否已注册人脸: 1是 0否' AFTER `status`,
ADD COLUMN `face_embedding` text COMMENT '人脸特征向量JSON' AFTER `has_face`;
