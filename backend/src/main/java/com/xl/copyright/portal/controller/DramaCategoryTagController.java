package com.xl.copyright.portal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xl.copyright.common.result.Result;
import com.xl.copyright.portal.entity.BizDramaCategoryTag;
import com.xl.copyright.portal.mapper.BizDramaCategoryTagMapper;
import com.xl.copyright.portal.vo.DramaCategoryTagVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Api(tags = "短剧分类标签")
@RestController
@RequestMapping("/portal/drama-category-tags")
@RequiredArgsConstructor
public class DramaCategoryTagController {

    private final BizDramaCategoryTagMapper categoryTagMapper;

    @ApiOperation("分类标签树")
    @GetMapping
    public Result<List<DramaCategoryTagVO>> listTree() {
        List<BizDramaCategoryTag> tags = categoryTagMapper.selectList(
                new LambdaQueryWrapper<BizDramaCategoryTag>()
                        .eq(BizDramaCategoryTag::getDelFlag, "0")
                        .orderByAsc(BizDramaCategoryTag::getSortNo)
                        .orderByAsc(BizDramaCategoryTag::getId));

        Map<Long, List<BizDramaCategoryTag>> childrenMap = tags.stream()
                .filter(tag -> tag.getParentId() != null && tag.getParentId() > 0)
                .collect(Collectors.groupingBy(BizDramaCategoryTag::getParentId));

        List<DramaCategoryTagVO> tree = tags.stream()
                .filter(tag -> tag.getParentId() == null || tag.getParentId() == 0)
                .map(tag -> toVO(tag, childrenMap.getOrDefault(tag.getId(), Collections.emptyList())))
                .collect(Collectors.toList());

        return Result.success(tree);
    }

    private DramaCategoryTagVO toVO(BizDramaCategoryTag tag, List<BizDramaCategoryTag> children) {
        return DramaCategoryTagVO.builder()
                .id(tag.getId())
                .parentId(tag.getParentId())
                .tagName(tag.getTagName())
                .children(children.stream()
                        .filter(Objects::nonNull)
                        .map(child -> toVO(child, Collections.emptyList()))
                        .collect(Collectors.toList()))
                .build();
    }
}
