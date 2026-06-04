UPDATE `biz_script_submission_file`
SET `ai_review_status` = CASE
  WHEN `ai_review_status` IN ('1', 'success') THEN '1'
  WHEN `ai_review_status` IN ('2', 'failed') THEN '2'
  ELSE '0'
END
WHERE `ai_review_status` IS NOT NULL;

ALTER TABLE `biz_script_submission_file`
  MODIFY COLUMN `ai_review_status` tinyint(1) DEFAULT 0 COMMENT 'AI评审状态：0-评审中 1-审核通过 2-审核未通过';
