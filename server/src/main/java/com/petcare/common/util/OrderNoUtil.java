package com.petcare.common.util;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.date.DateUtil;

import java.util.Date;

/**
 * 订单号生成工具类，生成基于时间戳+随机数的唯一订单号
 */
public class OrderNoUtil {

    /**
     * 生成订单号，格式为：yyyyMMddHHmmss + 4位随机数字
     * @return 订单号字符串
     */
    public static String generate() {
        String datetime = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        String random = RandomUtil.randomNumbers(4);
        return datetime + random;
    }
}
