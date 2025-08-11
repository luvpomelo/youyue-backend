package com.ly.usercenterbackendmaster.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用分页请求参数
 */
@Data
public class PageRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前是第几页
     */
    protected int pageNum = 1;

    /**
     * 每页显示多少条数据
     */
    protected int pageSize = 10;
}
