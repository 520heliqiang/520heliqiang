package com.xl.copyright.portal.dto;

import lombok.Data;


/**
 * 新增/草稿短剧请求
 */
@Data
public class DramaCreateRequest {

    /** 短剧ID（更新草稿时传入，为空则新建） */
    private Long dramaId;

    /** 作品名称 */
    private String title;

    /** 作品简介 */
    private String synopsis;

    /** 承诺总集数 */
    private Integer totalEpisodes;

    /** 是否AI作品：0-否 1-是 */
    private String aiIdentifier;

    /** 分类 */
    private String category;

    /** 短剧类型：1-短剧 2-AI真人剧 3-漫剧 4-解说漫剧 */
    private Integer dramaType;

    /** 男女频：male/female/universal */
    private String genderType;

    /** 站外付费别名 */
    private String paidAlias;

    /** 站外免费别名 */
    private String freeAlias;

    /** 横版封面图URL */
    private String coverUrl;

    /** 竖版封面图URL */
    private String coverUrlH;

    /** 上传方式：direct/baidu */
    private String uploadMethod;

    /** 百度网盘链接 */
    private String netdiskLink;

    /** 百度网盘提取码 */
    private String netdiskCode;

    /** 百度网盘补充说明 */
    private String netdiskNotes;

    /** 合同类型：exclusive/non_exclusive/buyout/joint */
    private String authType;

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
}
