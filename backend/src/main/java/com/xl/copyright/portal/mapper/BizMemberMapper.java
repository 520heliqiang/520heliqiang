package com.xl.copyright.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xl.copyright.portal.entity.BizMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 会员 Mapper
 */
@Mapper
public interface BizMemberMapper extends BaseMapper<BizMember> {

    @Select("SELECT * FROM biz_member WHERE phone = #{phone} AND del_flag = '0' LIMIT 1")
    BizMember selectByPhoneWithPassword(@Param("phone") String phone);

    @Select("SELECT * FROM biz_member WHERE member_id = #{memberId} AND del_flag = '0' LIMIT 1")
    BizMember selectByIdWithPassword(@Param("memberId") Long memberId);
}
