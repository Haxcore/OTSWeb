package com.supcon.trainWeb.Entity.enumClass;

public enum HSGYStatusCode_Enum {
    // 请求成功
    success("200", "请求成功"),
    // 服务器错误
    serverError("500", "服务器错误"),
    // 参数错误
    paramError("1001", "参数错误"),
    // 签名错误
    signError("1002", "签名错误");

    private String code;

    private String message;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    HSGYStatusCode_Enum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static HSGYStatusCode_Enum getHSGYStatusCode_Enum(String code) {
        for (HSGYStatusCode_Enum element : HSGYStatusCode_Enum.values()) {
            if (element.getCode().equalsIgnoreCase(code)) {
                return element;
            }
        }

        return null;
    }
}
