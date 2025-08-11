package com.ly.usercenterbackendmaster.model.enums;

import lombok.Getter;

@Getter
public enum TeamStatusEnum {

    PUBLIC(0, "公开"),
    PRIVATE(1, "私有"),
    SECRET(2, "加密");

    /**
     * 队伍状态
     */
    private final int value;

    /**
     * 队伍状态描述
     */
    private final String text;

    /**
     * 根据 value 获取枚举对象
     * @param value 队伍状态
     * @return 枚举对象
     */
    public static TeamStatusEnum of(Integer value) {
        if (value == null) {
            return null;
        }
        for (TeamStatusEnum statusEnum : TeamStatusEnum.values()) {
            if (statusEnum.getValue() == value) {
                return statusEnum;
            }
        }
        return null;
    }

    TeamStatusEnum(int value, String text) {
        this.value = value;
        this.text = text;
    }

}
