package com.xl.copyright.portal.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DramaCategoryTagVO {

    private Long id;

    private Long parentId;

    private String tagName;

    private List<DramaCategoryTagVO> children;
}
