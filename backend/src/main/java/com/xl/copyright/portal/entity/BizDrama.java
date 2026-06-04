package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 短剧表
 */
@Data
@TableName("biz_drama")
public class BizDrama implements Serializable {

    @TableId(value = "drama_id", type = IdType.AUTO)
    private Long dramaId;

    private Long memberId;

    /** 作品名称 */
    private String title;

    /** 分类 */
    private String category;

    /** 短剧类型：1-短剧 2-AI真人剧 3-漫剧 4-解说漫剧 */
    private Integer dramaType;

    /** 承诺总集数 */
    private Integer totalEpisodes;

    /** 作品简介 */
    private String synopsis;

    /** 是否AI作品：0-否 1-是 */
    @TableField("is_ai")
    private String aiIdentifier;

    /** 男女频：male-男频 female-女频 universal-通用 */
    @TableField("gender_target")
    private String genderType;

    /** 站外付费别名 */
    private String paidAlias;

    /** 站外免费别名 */
    private String freeAlias;

    /** 横版封面图URL（7:10） */
    @TableField("cover_horizontal")
    private String coverUrl;

    /** 竖版封面图URL（2:3） */
    @TableField("cover_vertical")
    private String coverUrlH;

    /** 上传方式：direct-直接上传 baidu-百度网盘 */
    @TableField("upload_type")
    private String uploadMethod;

    /** 百度网盘链接 */
    @TableField("baidu_link")
    private String netdiskLink;

    /** 百度网盘提取码 */
    @TableField("baidu_code")
    private String netdiskCode;

    /** 百度网盘补充说明 */
    @TableField("baidu_remark")
    private String netdiskNotes;

    /** 已上传集数 */
    private Integer uploadedEpisodes;

    /** 关联合同ID（一对多：多个短剧可属于同一合同） */
    private Long contractId;

    /** 视频项目ID（对接外部收益系统，替代原合同表 video_project_id） */
    private String videoProjectId;

    /** 总时长（分钟） */
    private Integer totalDuration;

    /** 是否首发：1-首发；2-非首发 */
    private Integer isFirstRelease;

    /** 首发时间类型：1-由乙方自定；2-指定时间 */
    private Integer firstReleaseTimeType;

    /** 首发指定时间（格式：yyyy-MM-dd:HH，如 2026-01-01:09） */
    private String firstReleaseTime;

    /** 转免时间类型：1-由乙方自定；2-指定时间 */
    private Integer freeTimeType;

    /** 转免指定时间（格式：yyyy-MM-dd:HH，如 2026-01-01:09） */
    private String freeTime;

    /** 授权性质：1-独占授权；2-排他授权；3-普通授权 */
    private Integer authNature;

    /** 转授权权利：1-含转授权权利；2-不含转授权权利 */
    private Integer subLicenseRight;

    /** 维权权利：1-含维权权利；2-不含维权权利 */
    private Integer rightsProtection;

    /** 运营模式：1-付费模式；2-免费模式；3-付费+免费模式 */
    private Integer operationMode;

    /** 合同类型：exclusive/non_exclusive/buyout/joint */
    private String authType;

    /** 导演 */
    private String director;

    /** 制片人 */
    private String producer;

    /** 制作金额范围：lt100/100to300/gt300 */
    private String productionBudget;

    /** 制作机构 */
    private String productionCompany;

    /** 编辑 */
    private String editor;

    /** 授权平台，逗号分隔（douyin,wechat,...） */
    private String platforms;

    /** 卡点意见 */
    @TableField("card_point_opinion")
    private String cardPointOpinion;

    /** 短剧简介（平台展示用，区别于 synopsis 作品简介） */
    @TableField("drama_intro")
    private String dramaIntro;

    /** 审核状态：draft/pending/reviewing/approved/rejected */
    private String auditStatus;

    /** 签约状态：unsigned/pending/signed */
    private String signStatus;

    /** 状态：0-正常 1-下架 */
    private String status;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /** 最新审核意见（非数据库字段，由接口查询填充） */
    @TableField(exist = false)
    private String auditOpinion;

    /** 关联合同编号（非数据库字段，由接口查询填充） */
    @TableField(exist = false)
    private String contractNo;
}
