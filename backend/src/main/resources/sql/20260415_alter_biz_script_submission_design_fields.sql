ALTER TABLE `biz_script_submission`
  ADD COLUMN `work_type` tinyint(1) DEFAULT NULL COMMENT '作品类型：1-剧本；2-小说' AFTER `submission_length`,
  ADD COLUMN `auth_mode` tinyint(1) DEFAULT NULL COMMENT '授权方式：1-作品授权；2-作品转让' AFTER `script_type`,
  ADD COLUMN `script_word_count` int(11) DEFAULT NULL COMMENT '剧本总字数' AFTER `auth_mode`;
