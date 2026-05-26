package com.petcare.common.util;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.petcare.config.PetCareConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 微信小程序工具类，封装微信登录相关接口
 */
@Component
@RequiredArgsConstructor
public class WxUtil {

    /** 宠伴行平台配置 */
    private final PetCareConfig petCareConfig;

    /** 微信code2Session接口地址模板 */
    private static final String CODE_2_SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    /**
     * 调用微信code2Session接口，通过临时登录码获取用户openid
     * @param code 微信临时登录码
     * @return 用户openid
     * @throws RuntimeException 接口调用失败时抛出
     */
    public String code2Session(String code) {
        PetCareConfig.WxConfig wx = petCareConfig.getWx();
        String url = String.format(CODE_2_SESSION_URL, wx.getAppid(), wx.getSecret(), code);
        String result = HttpUtil.get(url);
        JSONObject json = JSONUtil.parseObj(result);
        if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
            throw new RuntimeException("WeChat code2Session failed: " + result);
        }
        return json.getStr("openid");
    }
}
