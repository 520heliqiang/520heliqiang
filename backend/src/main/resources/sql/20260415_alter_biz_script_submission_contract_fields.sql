ALTER TABLE `biz_script_submission`
  ADD COLUMN `video_project_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '短剧项目ID' AFTER `script_id`,
  ADD COLUMN `contract_id` bigint(20) DEFAULT NULL COMMENT '关联合同ID' AFTER `video_project_id`,
  ADD COLUMN `auth_nature` tinyint(1) DEFAULT NULL COMMENT '授权性质：1-独占授权；2-排他授权；3-普通授权' AFTER `contract_id`,
  ADD COLUMN `sub_license_right` tinyint(1) DEFAULT NULL COMMENT '转授权权利：1-含转授权权利；2-不含转授权权利' AFTER `auth_nature`,
  ADD COLUMN `rights_protection` tinyint(1) DEFAULT NULL COMMENT '维权权利：1-含维权权利；2-不含维权权利' AFTER `sub_license_right`;
