package com.xl.copyright.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xl.copyright.portal.entity.BizVendor;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BizVendorMapper extends BaseMapper<BizVendor> {

    String findVendorByText(String vendorText);
}
