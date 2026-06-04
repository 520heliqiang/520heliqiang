package com.xl.copyright.common.service;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.xl.copyright.common.exception.BusinessException;
import com.xl.copyright.config.SmsProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 阿里云短信发送服务（aliyun-java-sdk-dysmsapi）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AliyunSmsService {

    private final SmsProperties smsProperties;

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @param type  类型：login / register
     */
    public void sendCode(String phone, String code, String type) {
        String templateCode = "register".equals(type)
                ? smsProperties.getRegisterTemplateCode()
                : smsProperties.getLoginTemplateCode();

        DefaultProfile profile = DefaultProfile.getProfile(
                "cn-hangzhou",
                smsProperties.getAccessKeyId(),
                smsProperties.getAccessKeySecret());
        IAcsClient client = new DefaultAcsClient(profile);

        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(phone);
        request.setSignName(smsProperties.getSignName());
        request.setTemplateCode(templateCode);
        request.setTemplateParam("{\"code\":\"" + code + "\"}");

        try {
            SendSmsResponse response = client.getAcsResponse(request);
            if (!"OK".equals(response.getCode())) {
                log.error("[SMS] 发送失败 phone={} code={} message={}",
                        phone, response.getCode(), response.getMessage());
                throw new BusinessException("短信发送失败，请稍后重试");
            }
            log.info("[SMS] 发送成功 phone={} type={}", phone, type);
        } catch (BusinessException e) {
            throw e;
        } catch (ClientException e) {
            log.error("[SMS] 发送异常 phone={} errCode={} errMsg={}",
                    phone, e.getErrCode(), e.getErrMsg(), e);
            throw new BusinessException("短信发送失败，请稍后重试");
        }
    }
}
