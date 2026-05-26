package com.petcare.common.constant;

/**
 * Redis相关常量定义类
 */
public class RedisConstants {

    /** 会话缓存Key前缀 */
    public static final String SESSION_PREFIX = "petcare:session:";

    /** 订单分布式锁Key前缀 */
    public static final String ORDER_LOCK_PREFIX = "petcare:order:lock:";

    /** 聊天消息计数Key前缀 */
    public static final String CHAT_COUNT_PREFIX = "petcare:chat:count:";
}
