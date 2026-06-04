package com.xl.copyright.portal.dto;

import lombok.Data;

import java.util.List;

@Data
public class DramaSupplementRequest {

    // ── 存入 biz_drama ──
    private String productionBudget;
    private String productionCompany;
    private String producer;
    private String director;
    private String editor;
    /** 卡点意见（对应 biz_drama.card_point_opinion） */
    private String plotNotes;
    /** 短剧简介-平台展示用（对应 biz_drama.drama_intro） */
    private String synopsis;
    private String platforms;

    // ── 存入 biz_drama_actor ──
    private List<ActorDTO> actors;

    // ── 存入 biz_drama_material ──
    private List<MaterialDTO> materials;

    // 兼容旧请求
    private String costTableUrl;
    private String rightsDeclUrl;
    private String productionProofUrl;
    private String copyrightProofUrl;

    @Data
    public static class ActorDTO {
        /** 对应前端 actor.name */
        private String name;
        private String gender;
        /** 对应前端 actor.bio */
        private String bio;
    }

    @Data
    public static class MaterialDTO {
        private String materialType;
        private String fileName;
        private String fileUrl;
        private Long fileSize;
    }
}
