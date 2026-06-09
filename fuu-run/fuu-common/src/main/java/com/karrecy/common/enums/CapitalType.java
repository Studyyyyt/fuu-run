package com.karrecy.common.enums;

import lombok.RequiredArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 明细类型
 */
@Getter
@RequiredArgsConstructor
public enum CapitalType {
    /**
     * 订单收益
     */
    ORDER_COMPLETE(0,"订单收益"),

    /**
     * 服务者提现
     */
    RECODE_PROVIDER(1,"服务者提现");

    private final Integer code;

    private final String type;

}
