package com.xl.copyright.portal.vo;

import lombok.Data;

import java.util.List;

/**
 * 补充信息 VO（聚合 biz_drama + biz_drama_actor + biz_drama_supplement）
 */
@Data
public class DramaSupplementVO {

    // ── from biz_drama ──
    private String productionBudget;
    private String productionCompany;
    private String producer;
    private String director;
    private String editor;
    /** card_point_opinion */
    private String plotNotes;
    /** drama_intro */
    private String synopsis;
    private String platforms;

    // ── from biz_drama_actor ──
    private List<ActorVO> actors;

    // ── from biz_drama_material ──
    private List<MaterialVO> materials;

    // 兼容旧前端字段
    private String costTableUrl;
    private String rightsDeclUrl;
    private String productionProofUrl;
    private String copyrightProofUrl;

    @Data
    public static class ActorVO {
        private String name;
        private String gender;
        private String bio;
    }

    @Data
    public static class MaterialVO {
        private String materialType;
        private String fileName;
        private String fileUrl;
        private Long fileSize;
    }
}
