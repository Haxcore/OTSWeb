package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/**
 * 积分商品订单状态
 * @author lijiaxin
 * @date 2024年3月15日
 */
public enum CreditOrderState_Enum {
    Ordered("x_0111"),
    Completed("4000_38"),
    OrderException("x_0112");

    private String state;

    CreditOrderState_Enum(String state) {
        this.state = state;
    }

    public String getState() {
        return LangHelper.getMessage(state);
    }

    public void setState(String state) {
        this.state = state;
    }
}
