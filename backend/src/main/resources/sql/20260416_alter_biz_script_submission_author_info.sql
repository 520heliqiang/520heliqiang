ALTER TABLE `biz_script_submission`
  ADD COLUMN `author_name` varchar(50) DEFAULT NULL COMMENT '作者姓名' AFTER `script_intro`,
  ADD COLUMN `author_pen_name` varchar(50) DEFAULT NULL COMMENT '作者笔名' AFTER `author_name`,
  ADD COLUMN `author_id_number` varchar(32) DEFAULT NULL COMMENT '作者身份证号' AFTER `author_pen_name`;
