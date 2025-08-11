package com.ly.usercenterbackendmaster.model.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户加入队伍请求体
 */
@Data
public class TeamJoinRequest implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 队伍 id
     */
    private Long teamId;

    /**
     * 队伍密码
     */
    private String password;

}
