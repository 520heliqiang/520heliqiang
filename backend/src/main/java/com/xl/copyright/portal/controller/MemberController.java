package com.xl.copyright.portal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xl.copyright.common.exception.BusinessException;
import com.xl.copyright.common.result.Result;
import com.xl.copyright.portal.dto.UpdateEmailRequest;
import com.xl.copyright.portal.dto.UpdateEnterpriseRequest;
import com.xl.copyright.portal.dto.UpdatePaymentRequest;
import com.xl.copyright.portal.dto.UpdatePasswordRequest;
import com.xl.copyright.portal.dto.UpdatePhoneRequest;
import com.xl.copyright.portal.dto.UpdateProfileRequest;
import com.xl.copyright.portal.entity.BizMember;
import com.xl.copyright.portal.entity.BizMemberEnterprise;
import com.xl.copyright.portal.entity.BizMemberPayment;
import com.xl.copyright.portal.mapper.BizMemberEnterpriseMapper;
import com.xl.copyright.portal.mapper.BizMemberMapper;
import com.xl.copyright.portal.mapper.BizMemberPaymentMapper;
import com.xl.copyright.portal.mapper.BizVendorMapper;
import com.xl.copyright.security.LoginUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

@Api(tags = "会员中心")
@RestController
@RequestMapping("/portal/members")
@RequiredArgsConstructor
public class MemberController {

    private final BizMemberMapper memberMapper;
    private final BizMemberPaymentMapper paymentMapper;
    private final BizMemberEnterpriseMapper enterpriseMapper;
    private final BizVendorMapper vendorMapper;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    @Qualifier("smsRedisTemplate")
    private StringRedisTemplate smsRedisTemplate;

    @ApiOperation("获取个人资料")
    @GetMapping("/profile")
    public Result<BizMember> getProfile(@AuthenticationPrincipal LoginUser loginUser) {
        BizMember member = memberMapper.selectById(loginUser.getMemberId());
        if (member != null) {
            member.setPassword(null);
        }
        return Result.success(member);
    }

    @ApiOperation("更新个人资料")
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody UpdateProfileRequest req,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        BizMember update = new BizMember();
        update.setMemberId(loginUser.getMemberId());
        update.setRealName(req.getRealName());
        update.setIdNumber(req.getIdNumber());
        update.setEmail(req.getEmail());
        update.setAddress(req.getAddress());
        update.setProfessionalIdentity(req.getProfessionalIdentity());
        update.setYearsInIndustry(req.getYearsInIndustry());
        update.setBio(req.getBio());
        if (req.getAvatar() != null && !req.getAvatar().isEmpty()) {
            update.setAvatar(req.getAvatar());
        }
        update.setUpdateBy(String.valueOf(loginUser.getMemberId()));
        update.setUpdateTime(LocalDateTime.now());
        memberMapper.updateById(update);
        return Result.success();
    }

    @ApiOperation("获取收款信息（entityType: personal/enterprise）")
    @GetMapping("/payment")
    public Result<BizMemberPayment> getPayment(
            @RequestParam(defaultValue = "personal") String entityType,
            @AuthenticationPrincipal LoginUser loginUser) {
        BizMemberPayment payment = paymentMapper.selectOne(
                new LambdaQueryWrapper<BizMemberPayment>()
                        .eq(BizMemberPayment::getMemberId, loginUser.getMemberId())
                        .eq(BizMemberPayment::getEntityType, entityType)
                        .orderByDesc(BizMemberPayment::getCreateTime)
                        .last("LIMIT 1")
        );
        return Result.success(payment);
    }

    @ApiOperation("保存收款信息（entityType: personal/enterprise）")
    @PutMapping("/payment")
    public Result<?> updatePayment(@RequestBody UpdatePaymentRequest req,
                                   @AuthenticationPrincipal LoginUser loginUser) {
        String entityType = req.getEntityType() != null ? req.getEntityType() : "personal";
        BizMemberPayment existing = paymentMapper.selectOne(
                new LambdaQueryWrapper<BizMemberPayment>()
                        .eq(BizMemberPayment::getMemberId, loginUser.getMemberId())
                        .eq(BizMemberPayment::getEntityType, entityType)
                        .orderByDesc(BizMemberPayment::getCreateTime)
                        .last("LIMIT 1")
        );
        LocalDateTime now = LocalDateTime.now();
        if (existing == null) {
            BizMemberPayment payment = new BizMemberPayment();
            payment.setMemberId(loginUser.getMemberId());
            payment.setEntityType(entityType);
            payment.setDefaultFlag("1");
            payment.setCreateTime(now);
            payment.setUpdateTime(now);
            mapPayment(payment, req);
            paymentMapper.insert(payment);
        } else {
            existing.setUpdateTime(now);
            mapPayment(existing, req);
            paymentMapper.updateById(existing);
        }
        return Result.success();
    }

    private void mapPayment(BizMemberPayment p, UpdatePaymentRequest req) {
        p.setAccountType(req.getAccountType());
        p.setBankName(req.getBankName());
        p.setBranchName(req.getBranchName());
        p.setAccountName(req.getAccountName());
        p.setAccountNumber(req.getAccountNumber());
        p.setTaxpayerType(req.getTaxpayerType());
        p.setInvoiceType(req.getInvoiceType());
    }

    @ApiOperation("获取企业信息")
    @GetMapping("/enterprise")
    public Result<BizMemberEnterprise> getEnterprise(@AuthenticationPrincipal LoginUser loginUser) {
        BizMemberEnterprise enterprise = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<BizMemberEnterprise>()
                        .eq(BizMemberEnterprise::getMemberId, loginUser.getMemberId())
                        .last("LIMIT 1"));
        return Result.success(enterprise);
    }

    @ApiOperation("保存企业信息")
    @PutMapping("/enterprise")
    public Result<?> updateEnterprise(@RequestBody UpdateEnterpriseRequest req,
                                      @AuthenticationPrincipal LoginUser loginUser) {
        BizMemberEnterprise existing = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<BizMemberEnterprise>()
                        .eq(BizMemberEnterprise::getMemberId, loginUser.getMemberId())
                        .last("LIMIT 1"));
        // 根据企业全称精确匹配 biz_vendor.vendor_text，有匹配则写入 vendor 编码
        String vendor = null;
        if (req.getCompanyName() != null && !req.getCompanyName().isEmpty()) {
            vendor = vendorMapper.findVendorByText(req.getCompanyName());
        }

        LocalDateTime now = LocalDateTime.now();
        if (existing == null) {
            BizMemberEnterprise enterprise = new BizMemberEnterprise();
            enterprise.setMemberId(loginUser.getMemberId());
            enterprise.setCreateTime(now);
            enterprise.setUpdateTime(now);
            mapEnterprise(enterprise, req);
            enterprise.setVendor(vendor);
            enterpriseMapper.insert(enterprise);
        } else {
            existing.setUpdateTime(now);
            mapEnterprise(existing, req);
            existing.setVendor(vendor);
            enterpriseMapper.updateById(existing);
        }
        return Result.success();
    }

    private void mapEnterprise(BizMemberEnterprise e, UpdateEnterpriseRequest req) {
        e.setCompanyName(req.getCompanyName());
        e.setCompanyType(req.getCompanyType());
        e.setCreditCode(req.getCreditCode());
        e.setContactName(req.getContactName());
        e.setContactTitle(req.getContactTitle());
        e.setContactPhone(req.getContactPhone());
        e.setCompanyEmail(req.getContactEmail());
        e.setAddress(req.getAddress());
        if (req.getLicenseUrl() != null && !req.getLicenseUrl().isEmpty()) {
            e.setLicenseUrl(req.getLicenseUrl());
        }
    }

    @ApiOperation("修改邮箱")
    @PutMapping("/email")
    public Result<?> updateEmail(@RequestBody UpdateEmailRequest req,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        // 校验邮箱是否已被其他账号使用
        BizMember existing = memberMapper.selectOne(
                new LambdaQueryWrapper<BizMember>()
                        .eq(BizMember::getEmail, req.getEmail())
                        .ne(BizMember::getMemberId, loginUser.getMemberId()));
        if (existing != null) {
            throw new BusinessException("该邮箱已被其他账号使用");
        }
        BizMember update = new BizMember();
        update.setMemberId(loginUser.getMemberId());
        update.setEmail(req.getEmail());
        update.setUpdateBy(String.valueOf(loginUser.getMemberId()));
        update.setUpdateTime(LocalDateTime.now());
        memberMapper.updateById(update);
        return Result.success();
    }

    @ApiOperation("更换手机号")
    @PutMapping("/phone")
    public Result<?> updatePhone(@RequestBody UpdatePhoneRequest req,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        // 1. 校验验证码
        String codeKey = "sms:code:" + req.getPhone();
        String storedCode = smsRedisTemplate.opsForValue().get(codeKey);
        if (storedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!storedCode.equals(req.getSmsCode())) {
            throw new BusinessException("验证码错误");
        }

        // 2. 新手机号不能与其他账号重复
        BizMember existing = memberMapper.selectOne(
                new LambdaQueryWrapper<BizMember>()
                        .eq(BizMember::getPhone, req.getPhone())
                        .ne(BizMember::getMemberId, loginUser.getMemberId()));
        if (existing != null) {
            throw new BusinessException("该手机号已被其他账号使用");
        }

        // 3. 更新手机号
        BizMember update = new BizMember();
        update.setMemberId(loginUser.getMemberId());
        update.setPhone(req.getPhone());
        update.setUpdateBy(String.valueOf(loginUser.getMemberId()));
        update.setUpdateTime(LocalDateTime.now());
        memberMapper.updateById(update);

        // 4. 删除已用验证码
        smsRedisTemplate.delete(codeKey);

        return Result.success();
    }

    @ApiOperation("登录密码状态")
    @GetMapping("/password/status")
    public Result<Boolean> getPasswordStatus(@AuthenticationPrincipal LoginUser loginUser) {
        BizMember member = memberMapper.selectByIdWithPassword(loginUser.getMemberId());
        return Result.success(member != null && hasText(member.getPassword()));
    }

    @ApiOperation("设置/修改登录密码")
    @PutMapping("/password")
    public Result<?> updatePassword(@Valid @RequestBody UpdatePasswordRequest req,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        BizMember member = memberMapper.selectByIdWithPassword(loginUser.getMemberId());
        if (member == null) {
            throw new BusinessException("用户不存在");
        }

        String storedPassword = member.getPassword();
        if (hasText(storedPassword)) {
            if (!hasText(req.getCurrentPassword())) {
                throw new BusinessException("请输入当前密码");
            }
            if (!passwordMatches(req.getCurrentPassword(), storedPassword)) {
                throw new BusinessException("当前密码错误");
            }
            if (passwordMatches(req.getNewPassword(), storedPassword)) {
                throw new BusinessException("新密码不能与当前密码一致");
            }
        }

        BizMember update = new BizMember();
        update.setMemberId(loginUser.getMemberId());
        update.setPassword(passwordEncoder.encode(req.getNewPassword()));
        update.setUpdateBy(String.valueOf(loginUser.getMemberId()));
        update.setUpdateTime(LocalDateTime.now());
        memberMapper.updateById(update);

        return Result.success();
    }

    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (isLegacyPlainPassword(storedPassword)) {
            return storedPassword.equals(rawPassword);
        }
        return passwordEncoder.matches(rawPassword, storedPassword);
    }

    private boolean isLegacyPlainPassword(String storedPassword) {
        return storedPassword != null
                && !(storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$"));
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
