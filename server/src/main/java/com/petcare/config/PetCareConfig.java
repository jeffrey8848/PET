package com.petcare.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 宠伴行平台统一配置类，绑定petcare前缀下的所有配置项
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "petcare")
public class PetCareConfig {

    /** 微信小程序配置 */
    private WxConfig wx = new WxConfig();

    /** 腾讯云COS对象存储配置 */
    private CosConfig cos = new CosConfig();

    /** 会话配置 */
    private SessionConfig session = new SessionConfig();

    /** 聊天配置 */
    private ChatConfig chat = new ChatConfig();

    /** 视频配置 */
    private VideoConfig video = new VideoConfig();

    /** 分布式锁配置 */
    private LockConfig lock = new LockConfig();

    /** 订单配置 */
    private OrderConfig order = new OrderConfig();

    /** 管理员配置 */
    private AdminConfig admin = new AdminConfig();

    /**
     * 微信小程序配置
     */
    @Data
    public static class WxConfig {
        /** 小程序AppID */
        private String appid;
        /** 小程序AppSecret */
        private String secret;
        /** 微信支付商户号 */
        private String mchId;
        /** 微信支付商户密钥 */
        private String mchKey;
        /** 微信支付回调通知地址 */
        private String notifyUrl;
    }

    /**
     * 腾讯云COS对象存储配置
     */
    @Data
    public static class CosConfig {
        /** 腾讯云SecretId */
        private String secretId;
        /** 腾讯云SecretKey */
        private String secretKey;
        /** 存储桶名称 */
        private String bucket;
        /** 存储桶所属地域 */
        private String region;
    }

    /**
     * 会话配置
     */
    @Data
    public static class SessionConfig {
        /** 会话超时时间（秒），默认7200秒 */
        private Long timeout = 7200L;
        /** 会话Token在Redis中的Key前缀 */
        private String tokenPrefix = "petcare:session:";
    }

    /**
     * 聊天配置
     */
    @Data
    public static class ChatConfig {
        /** 聊天消息最大缓存条数，默认100条 */
        private Integer maxCount = 100;
    }

    /**
     * 视频配置
     */
    @Data
    public static class VideoConfig {
        /** 视频过期天数，默认30天 */
        private Integer expireDays = 30;
        /** 视频临时URL有效时长（分钟），默认30分钟 */
        private Integer tempUrlMinutes = 30;
    }

    /**
     * 分布式锁配置
     */
    @Data
    public static class LockConfig {
        /** 锁超时时间（秒），默认30秒 */
        private Long timeout = 30L;
    }

    /**
     * 订单配置
     */
    @Data
    public static class OrderConfig {
        /** 订单锁在Redis中的Key前缀 */
        private String lockPrefix = "petcare:order:lock:";
    }

    /**
     * 管理员配置
     */
    @Data
    public static class AdminConfig {
        /** 管理员用户名 */
        private String username = "admin";
        /** 管理员密码 */
        private String password = "admin123";
    }
}
