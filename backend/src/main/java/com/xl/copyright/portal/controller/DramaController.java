package com.xl.copyright.portal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xl.copyright.common.result.Result;
import com.xl.copyright.portal.dto.DramaCreateRequest;
import com.xl.copyright.portal.dto.DramaSupplementRequest;
import com.xl.copyright.portal.entity.BizContract;
import com.xl.copyright.portal.entity.BizDrama;
import com.xl.copyright.portal.entity.BizDramaActor;
import com.xl.copyright.portal.entity.BizDramaAudit;
import com.xl.copyright.portal.entity.BizDramaMaterial;
import com.xl.copyright.portal.mapper.BizContractMapper;
import com.xl.copyright.portal.mapper.BizDramaActorMapper;
import com.xl.copyright.portal.mapper.BizDramaAuditMapper;
import com.xl.copyright.portal.mapper.BizDramaMaterialMapper;
import com.xl.copyright.portal.mapper.BizDramaMapper;
import com.xl.copyright.portal.service.FeishuBotMessageService;
import com.xl.copyright.portal.vo.DramaSupplementVO;
import com.xl.copyright.security.LoginUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "短剧管理")
@RestController
@RequestMapping("/portal/dramas")
@RequiredArgsConstructor
public class DramaController {

    private final BizDramaMapper dramaMapper;
    private final BizContractMapper contractMapper;
    private final BizDramaAuditMapper auditMapper;
    private final BizDramaMaterialMapper dramaMaterialMapper;
    private final BizDramaActorMapper actorMapper;
    private final FeishuBotMessageService feishuBotMessageService;

    private static final List<String> PENDING_STATUSES = Arrays.asList(
            "pending_confirm_a", "pending_confirm_b", "pending_review",
            "pending_sign_a", "pending_sign_b", "pending_sign");
    private static final String MATERIAL_COST_RATIO = "cost_ratio";
    private static final String MATERIAL_RIGHTS_DECLARATION = "rights_declaration";
    private static final String MATERIAL_PRODUCTION_PROOF = "production_proof";
    private static final String MATERIAL_COPYRIGHT_PROOF = "copyright_proof";
    private static final DateTimeFormatter FEISHU_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @ApiOperation("短剧列表")
    @GetMapping
    public Result<?> listDramas(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String auditStatus,
            @RequestParam(required = false) String signStatus,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal LoginUser loginUser) {

        Long memberId = loginUser.getMemberId();

        LambdaQueryWrapper<BizDrama> wrapper = new LambdaQueryWrapper<BizDrama>()
                .eq(BizDrama::getMemberId, memberId)
                .eq(auditStatus != null && !auditStatus.isEmpty(), BizDrama::getAuditStatus, auditStatus)
                .like(keyword != null && !keyword.isEmpty(), BizDrama::getTitle, keyword);

        // 签约状态过滤：从合同表计算，再转换为 drama_id / contract_id 条件
        if (signStatus != null && !signStatus.isEmpty()) {
            applySignStatusFilter(wrapper, memberId, signStatus);
        }

        wrapper.orderByDesc(BizDrama::getCreateTime);
        Page<BizDrama> pageResult = dramaMapper.selectPage(new Page<>(page, size), wrapper);

        // 批量从合同表获取签约状态，覆盖 drama.signStatus
        List<BizDrama> records = pageResult.getRecords();
        if (!records.isEmpty()) {
            Set<Long> contractIds = records.stream()
                    .map(BizDrama::getContractId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Long, String> contractStatusMap = contractIds.isEmpty()
                    ? Collections.emptyMap()
                    : contractMapper.selectBatchIds(contractIds).stream()
                            .collect(Collectors.toMap(BizContract::getContractId, BizContract::getContractStatus));
            records.forEach(d -> d.setSignStatus(computeSignStatus(d.getContractId(), contractStatusMap)));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", pageResult.getTotal());
        result.put("records", records);
        return Result.success(result);
    }

    /** 根据合同表计算短剧的签约状态 */
    private String computeSignStatus(Long contractId, Map<Long, String> contractStatusMap) {
        if (contractId == null) return "unsigned";
        String cs = contractStatusMap.get(contractId);
        if (cs == null) return "unsigned";
        if ("active".equals(cs) || "expired".equals(cs)) return "signed";
        if (PENDING_STATUSES.contains(cs)) return "pending";
        return "unsigned";
    }

    /** 签约状态过滤条件注入 */
    private void applySignStatusFilter(LambdaQueryWrapper<BizDrama> wrapper, Long memberId, String signStatus) {
        if ("signed".equals(signStatus)) {
            List<Long> ids = contractMapper.selectList(
                    new LambdaQueryWrapper<BizContract>()
                            .eq(BizContract::getMemberId, memberId)
                            .eq(BizContract::getContractStatus, "active")
                            .select(BizContract::getContractId))
                    .stream().map(BizContract::getContractId).collect(Collectors.toList());
            wrapper.apply(ids.isEmpty(), "1 = 0").in(!ids.isEmpty(), BizDrama::getContractId, ids);

        } else if ("pending".equals(signStatus)) {
            List<Long> ids = contractMapper.selectList(
                    new LambdaQueryWrapper<BizContract>()
                            .eq(BizContract::getMemberId, memberId)
                            .in(BizContract::getContractStatus, PENDING_STATUSES)
                            .select(BizContract::getContractId))
                    .stream().map(BizContract::getContractId).collect(Collectors.toList());
            wrapper.apply(ids.isEmpty(), "1 = 0").in(!ids.isEmpty(), BizDrama::getContractId, ids);

        } else if ("unsigned".equals(signStatus)) {
            // 找出 signed/pending 的 contractId，排除这些短剧
            List<Long> activePendingIds = contractMapper.selectList(
                    new LambdaQueryWrapper<BizContract>()
                            .eq(BizContract::getMemberId, memberId)
                            .and(w -> w.eq(BizContract::getContractStatus, "active")
                                    .or().in(BizContract::getContractStatus, PENDING_STATUSES))
                            .select(BizContract::getContractId))
                    .stream().map(BizContract::getContractId).collect(Collectors.toList());
            if (!activePendingIds.isEmpty()) {
                wrapper.and(w -> w.isNull(BizDrama::getContractId)
                        .or().notIn(BizDrama::getContractId, activePendingIds));
            }
            // activePendingIds 为空时不加条件，即全部短剧都是 unsigned，不需要过滤
        }
    }

    @ApiOperation("新增短剧（直接提交审核）")
    @PostMapping
    public Result<?> createDrama(@RequestBody DramaCreateRequest req,
                                  @AuthenticationPrincipal LoginUser loginUser) {
        String memberId = String.valueOf(loginUser.getMemberId());
        LocalDateTime now = LocalDateTime.now();
        BizDrama drama = new BizDrama();
        drama.setMemberId(loginUser.getMemberId());
        drama.setAuditStatus("pending");
        drama.setSignStatus("unsigned");
        drama.setUploadedEpisodes(0);
        drama.setCreateBy(memberId);
        drama.setUpdateBy(memberId);
        drama.setCreateTime(now);
        drama.setUpdateTime(now);
        mapFromRequest(drama, req);
        dramaMapper.insert(drama);
        sendDramaSubmittedMessage(drama, now);
        return Result.success(drama.getDramaId());
    }

    @ApiOperation("保存草稿（新建或更新）")
    @PostMapping("/draft")
    public Result<?> saveDraft(@RequestBody DramaCreateRequest req,
                                @AuthenticationPrincipal LoginUser loginUser) {
        String memberId = String.valueOf(loginUser.getMemberId());
        LocalDateTime now = LocalDateTime.now();
        BizDrama drama;
        if (req.getDramaId() != null) {
            drama = dramaMapper.selectById(req.getDramaId());
            if (drama == null || !drama.getMemberId().equals(loginUser.getMemberId())) {
                return Result.error("草稿不存在");
            }
            if (!"draft".equals(drama.getAuditStatus())) {
                return Result.error("只能编辑草稿状态的短剧");
            }
            drama.setUpdateBy(memberId);
            drama.setUpdateTime(now);
        } else {
            drama = new BizDrama();
            drama.setMemberId(loginUser.getMemberId());
            drama.setAuditStatus("draft");
            drama.setSignStatus("unsigned");
            drama.setUploadedEpisodes(0);
            drama.setCreateBy(memberId);
            drama.setUpdateBy(memberId);
            drama.setCreateTime(now);
            drama.setUpdateTime(now);
        }
        mapFromRequest(drama, req);
        if (req.getDramaId() != null) {
            dramaMapper.updateById(drama);
        } else {
            dramaMapper.insert(drama);
        }
        return Result.success(drama.getDramaId());
    }

    @ApiOperation("获取短剧详情")
    @GetMapping("/{id}")
    public Result<?> getDrama(@PathVariable Long id,
                               @AuthenticationPrincipal LoginUser loginUser) {
        BizDrama drama = dramaMapper.selectById(id);
        if (drama == null || !drama.getMemberId().equals(loginUser.getMemberId())) {
            return Result.error("短剧不存在");
        }
        // 从合同表实时计算签约状态（与列表保持一致），同时回填合同编号
        if (drama.getContractId() != null) {
            BizContract contract = contractMapper.selectById(drama.getContractId());
            Map<Long, String> contractStatusMap = contract != null
                    ? Collections.singletonMap(contract.getContractId(), contract.getContractStatus())
                    : Collections.emptyMap();
            drama.setSignStatus(computeSignStatus(drama.getContractId(), contractStatusMap));
            if (contract != null) {
                drama.setContractNo(contract.getContractNo());
            }
        } else {
            drama.setSignStatus("unsigned");
        }
        // 审核未通过时，查最新审核意见
        if ("rejected".equals(drama.getAuditStatus())) {
            BizDramaAudit audit = auditMapper.selectOne(
                    new LambdaQueryWrapper<BizDramaAudit>()
                            .eq(BizDramaAudit::getDramaId, id)
                            .orderByDesc(BizDramaAudit::getCreateTime)
                            .last("LIMIT 1")
            );
            if (audit != null) {
                drama.setAuditOpinion(audit.getAuditOpinion());
            }
        }
        return Result.success(drama);
    }

    @ApiOperation("提交草稿审核")
    @PostMapping("/{id}/submit")
    public Result<?> submitDraft(@PathVariable Long id,
                                  @RequestBody DramaCreateRequest req,
                                  @AuthenticationPrincipal LoginUser loginUser) {
        BizDrama drama = dramaMapper.selectById(id);
        if (drama == null || !drama.getMemberId().equals(loginUser.getMemberId())) {
            return Result.error("短剧不存在");
        }
        if (!"draft".equals(drama.getAuditStatus())) {
            return Result.error("只能提交草稿状态的短剧");
        }
        mapFromRequest(drama, req);
        drama.setAuditStatus("pending");
        drama.setUpdateBy(String.valueOf(loginUser.getMemberId()));
        drama.setUpdateTime(LocalDateTime.now());
        dramaMapper.updateById(drama);
        sendDramaSubmittedMessage(drama, drama.getUpdateTime());
        return Result.success(drama.getDramaId());
    }

    @ApiOperation("获取补充信息")
    @GetMapping("/{id}/supplement")
    public Result<?> getSupplement(@PathVariable Long id,
                                   @AuthenticationPrincipal LoginUser loginUser) {
        BizDrama drama = dramaMapper.selectById(id);
        if (drama == null || !drama.getMemberId().equals(loginUser.getMemberId())) {
            return Result.error("短剧不存在");
        }

        DramaSupplementVO vo = new DramaSupplementVO();

        // 1. 从 biz_drama 读制作信息
        vo.setProductionBudget(drama.getProductionBudget());
        vo.setProductionCompany(drama.getProductionCompany());
        vo.setProducer(drama.getProducer());
        vo.setDirector(drama.getDirector());
        vo.setEditor(drama.getEditor());
        vo.setPlotNotes(drama.getCardPointOpinion());
        vo.setSynopsis(drama.getDramaIntro());
        vo.setPlatforms(drama.getPlatforms());

        // 2. 从 biz_drama_actor 读演员列表
        List<BizDramaActor> actorList = actorMapper.selectList(
                new LambdaQueryWrapper<BizDramaActor>()
                        .eq(BizDramaActor::getDramaId, id)
                        .orderByAsc(BizDramaActor::getSortOrder)
        );
        List<DramaSupplementVO.ActorVO> actorVOs = actorList.stream().map(a -> {
            DramaSupplementVO.ActorVO av = new DramaSupplementVO.ActorVO();
            av.setName(a.getActorName());
            av.setGender(a.getGender());
            av.setBio(a.getIntroduction());
            return av;
        }).collect(Collectors.toList());
        vo.setActors(actorVOs);

        List<BizDramaMaterial> materials = dramaMaterialMapper.selectList(
                new LambdaQueryWrapper<BizDramaMaterial>()
                        .eq(BizDramaMaterial::getDramaId, id)
                        .eq(BizDramaMaterial::getDelFlag, "0")
                        .orderByAsc(BizDramaMaterial::getMaterialId)
        );
        List<DramaSupplementVO.MaterialVO> materialVOs = materials.stream().map(item -> {
            DramaSupplementVO.MaterialVO materialVO = new DramaSupplementVO.MaterialVO();
            materialVO.setMaterialType(item.getMaterialType());
            materialVO.setFileName(item.getFileName());
            materialVO.setFileUrl(item.getFileUrl());
            materialVO.setFileSize(item.getFileSize());
            return materialVO;
        }).collect(Collectors.toList());
        vo.setMaterials(materialVOs);

        Map<String, BizDramaMaterial> materialMap = materials.stream().collect(Collectors.toMap(
                BizDramaMaterial::getMaterialType,
                item -> item,
                (left, right) -> left,
                LinkedHashMap::new
        ));
        vo.setCostTableUrl(materialUrl(materialMap, MATERIAL_COST_RATIO));
        vo.setRightsDeclUrl(materialUrl(materialMap, MATERIAL_RIGHTS_DECLARATION));
        vo.setProductionProofUrl(materialUrl(materialMap, MATERIAL_PRODUCTION_PROOF));
        vo.setCopyrightProofUrl(materialUrl(materialMap, MATERIAL_COPYRIGHT_PROOF));

        return Result.success(vo);
    }

    @ApiOperation("保存补充信息")
    @Transactional(rollbackFor = Exception.class)
    @PutMapping("/{id}/supplement")
    public Result<?> saveSupplement(@PathVariable Long id,
                                    @RequestBody DramaSupplementRequest req,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        BizDrama drama = dramaMapper.selectById(id);
        if (drama == null || !drama.getMemberId().equals(loginUser.getMemberId())) {
            return Result.error("短剧不存在");
        }

        // 1. 更新 biz_drama 制作信息字段
        drama.setProductionBudget(req.getProductionBudget());
        drama.setProductionCompany(req.getProductionCompany());
        drama.setProducer(req.getProducer());
        drama.setDirector(req.getDirector());
        drama.setEditor(req.getEditor());
        drama.setCardPointOpinion(req.getPlotNotes());
        drama.setDramaIntro(req.getSynopsis());
        drama.setPlatforms(req.getPlatforms());
        dramaMapper.updateById(drama);

        // 2. 演员：软删除旧数据，再批量插入
        actorMapper.delete(
                new LambdaQueryWrapper<BizDramaActor>()
                        .eq(BizDramaActor::getDramaId, id)
        );
        if (req.getActors() != null) {
            for (int i = 0; i < req.getActors().size(); i++) {
                DramaSupplementRequest.ActorDTO dto = req.getActors().get(i);
                BizDramaActor actor = new BizDramaActor();
                actor.setDramaId(id);
                actor.setActorName(dto.getName());
                actor.setGender(dto.getGender());
                actor.setIntroduction(dto.getBio());
                actor.setSortOrder(i + 1);
                actorMapper.insert(actor);
            }
        }

        List<DramaSupplementRequest.MaterialDTO> materials = normalizeMaterials(req);
        dramaMaterialMapper.delete(
                new LambdaQueryWrapper<BizDramaMaterial>()
                        .eq(BizDramaMaterial::getDramaId, id)
        );
        for (DramaSupplementRequest.MaterialDTO item : materials) {
            if (item == null || isBlank(item.getMaterialType()) || isBlank(item.getFileUrl())) {
                continue;
            }
            BizDramaMaterial material = new BizDramaMaterial();
            material.setDramaId(id);
            material.setMaterialType(item.getMaterialType());
            material.setFileName(item.getFileName());
            material.setFileUrl(item.getFileUrl());
            material.setFileSize(item.getFileSize());
            material.setDelFlag("0");
            dramaMaterialMapper.insert(material);
        }

        return Result.success();
    }

    @ApiOperation("删除草稿")
    @DeleteMapping("/{id}")
    public Result<?> deleteDrama(@PathVariable Long id,
                                  @AuthenticationPrincipal LoginUser loginUser) {
        BizDrama drama = dramaMapper.selectById(id);
        if (drama == null || !drama.getMemberId().equals(loginUser.getMemberId())) {
            return Result.error("短剧不存在");
        }
        if (!"draft".equals(drama.getAuditStatus())) {
            return Result.error("只能删除草稿状态的短剧");
        }
        dramaMapper.deleteById(id);
        return Result.success();
    }

    private List<DramaSupplementRequest.MaterialDTO> normalizeMaterials(DramaSupplementRequest req) {
        List<DramaSupplementRequest.MaterialDTO> materials = new ArrayList<>();
        if (req.getMaterials() != null && !req.getMaterials().isEmpty()) {
            materials.addAll(req.getMaterials());
        } else {
            addLegacyMaterial(materials, MATERIAL_COST_RATIO, req.getCostTableUrl());
            addLegacyMaterial(materials, MATERIAL_RIGHTS_DECLARATION, req.getRightsDeclUrl());
            addLegacyMaterial(materials, MATERIAL_PRODUCTION_PROOF, req.getProductionProofUrl());
            addLegacyMaterial(materials, MATERIAL_COPYRIGHT_PROOF, req.getCopyrightProofUrl());
        }
        return materials;
    }

    private void addLegacyMaterial(List<DramaSupplementRequest.MaterialDTO> materials, String materialType, String fileUrl) {
        if (isBlank(fileUrl)) {
            return;
        }
        DramaSupplementRequest.MaterialDTO material = new DramaSupplementRequest.MaterialDTO();
        material.setMaterialType(materialType);
        material.setFileUrl(fileUrl);
        materials.add(material);
    }

    private String materialUrl(Map<String, BizDramaMaterial> materialMap, String materialType) {
        BizDramaMaterial material = materialMap.get(materialType);
        return material == null ? null : material.getFileUrl();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void sendDramaSubmittedMessage(BizDrama drama, LocalDateTime submissionTime) {
        feishuBotMessageService.sendDramaSubmittedMessage(
                drama.getTitle(),
                dramaTypeLabel(drama.getDramaType()),
                genderTypeLabel(drama.getGenderType()),
                formatFeishuTime(submissionTime));
    }

    private String dramaTypeLabel(Integer value) {
        if (value == null) {
            return "-";
        }
        switch (value) {
            case 1:
                return "短剧";
            case 2:
                return "AI真人剧";
            case 3:
                return "漫剧";
            case 4:
                return "解说漫剧";
            default:
                return String.valueOf(value);
        }
    }

    private String genderTypeLabel(String value) {
        if ("male".equals(value)) {
            return "男频";
        }
        if ("female".equals(value)) {
            return "女频";
        }
        if ("universal".equals(value) || "general".equals(value)) {
            return "通用";
        }
        return isBlank(value) ? "-" : value;
    }

    private String formatFeishuTime(LocalDateTime value) {
        return value == null ? "-" : FEISHU_TIME_FORMATTER.format(value);
    }

    private void mapFromRequest(BizDrama drama, DramaCreateRequest req) {
        drama.setTitle(req.getTitle());
        drama.setSynopsis(req.getSynopsis());
        drama.setTotalEpisodes(req.getTotalEpisodes());
        drama.setAiIdentifier(req.getAiIdentifier());
        drama.setCategory(req.getCategory());
        drama.setDramaType(req.getDramaType());
        drama.setGenderType(req.getGenderType());
        drama.setPaidAlias(req.getPaidAlias());
        drama.setFreeAlias(req.getFreeAlias());
        drama.setCoverUrl(req.getCoverUrl());
        drama.setCoverUrlH(req.getCoverUrlH());
        drama.setUploadMethod(req.getUploadMethod());
        drama.setNetdiskLink(req.getNetdiskLink());
        drama.setNetdiskCode(req.getNetdiskCode());
        drama.setNetdiskNotes(req.getNetdiskNotes());
        drama.setAuthType(req.getAuthType());
        drama.setTotalDuration(req.getTotalDuration());
        drama.setIsFirstRelease(req.getIsFirstRelease());
        drama.setFirstReleaseTimeType(req.getFirstReleaseTimeType());
        drama.setFirstReleaseTime(req.getFirstReleaseTime());
        drama.setFreeTimeType(req.getFreeTimeType());
        drama.setFreeTime(req.getFreeTime());
        drama.setAuthNature(req.getAuthNature());
        drama.setSubLicenseRight(req.getSubLicenseRight());
        drama.setRightsProtection(req.getRightsProtection());
        drama.setOperationMode(req.getOperationMode());
    }

}
