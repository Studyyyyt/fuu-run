package com.karrecy.common.enums;

import com.karrecy.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 用户类型
 */
@Getter
@RequiredArgsConstructor
public enum UserType {

    /**
     * 超级管理员
     */
    SUPER_ADMIN(0,"super_admin"),

    /**
     * 普通管理员
     */
    COMMON_ADMIN(2,"common_admin"),

    /**
     * 普通用户
     */
    COMMON_USER(3,"common_user"),

    /**
     * 服务提供者
     */
    PROVIDER_USER(4,"provider_user"),

    /**
     * 商家
     */
    MERCHANT_USER(5,"merchant_user"),

    /**
     * 系统
     */
    SYSTEM(6,"system");

    private final Integer code;

    private final String userType;

    public static UserType getByCode(Integer code) {
        if (code == null) {
            return COMMON_USER;
        }
        for (UserType userType : UserType.values()) {
            if (userType.getCode().equals(code)) {
                return userType;
            }
        }
        throw new RuntimeException("根据code匹配用户类型失败-"+code);
    }
    public static UserType getByUserType(String userType) {
        for (UserType type : UserType.values()) {
            if (StringUtils.contains(userType, type.getUserType())) {
                return type;
            }
        }
        throw new RuntimeException("根据string匹配用户类型失败-"+userType);
    }
}
