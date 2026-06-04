ALTER TABLE `biz_script_submission`
  ADD COLUMN `auth_type` varchar(30) DEFAULT NULL COMMENT '合同类型：exclusive/non_exclusive/buyout/joint' AFTER `auth_mode`;
