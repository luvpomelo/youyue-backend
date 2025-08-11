package com.ly.usercenterbackendmaster.easyExcel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 家庭表格用户信息
 */
@Data
public class HomeTableUserInfo {
    /**
     * id
     */
    @ExcelProperty("成员编号")
    private String homeCode;

    /**
     * 用户昵称
     */
    @ExcelProperty("成员昵称")
    private String username;
}
