UPDATE `biz_script_submission`
SET `sign_status` = CASE
  WHEN `submit_status` = 5 AND (`sign_status` IS NULL OR `sign_status` = '' OR `sign_status` = 'unsigned') THEN 'signed'
  WHEN `submit_status` = 4 AND (`sign_status` IS NULL OR `sign_status` = '' OR `sign_status` = 'unsigned') THEN 'pending'
  WHEN `submit_status` = 3 AND (`sign_status` IS NULL OR `sign_status` = '') THEN 'unsigned'
  ELSE `sign_status`
END
WHERE `submit_status` IN (3, 4, 5);

UPDATE `biz_script_submission`
SET `submit_status` = CASE
  WHEN `submit_status` IN (3, 4, 5) THEN 3
  WHEN `submit_status` = 6 THEN 4
  ELSE `submit_status`
END
WHERE `submit_status` IN (3, 4, 5, 6);

ALTER TABLE `biz_script_submission`
  MODIFY COLUMN `submit_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '投稿状态：0-草稿 1-待审核 2-审核中 3-审核通过 4-审核不通过',
  MODIFY COLUMN `sign_status` varchar(20) DEFAULT 'unsigned' COMMENT '签约状态(unsigned-未签约 pending-待签约 signed-已签约)';
