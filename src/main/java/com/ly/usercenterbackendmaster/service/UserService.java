package com.ly.usercenterbackendmaster.service;

import com.ly.usercenterbackendmaster.common.BaseResponse;
import com.ly.usercenterbackendmaster.model.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ly.usercenterbackendmaster.model.vo.UserVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

import static com.ly.usercenterbackendmaster.contant.UserConstant.ADMIN_ROLE;
import static com.ly.usercenterbackendmaster.contant.UserConstant.USER_LOGIN_STATE;

/**
 * 用户服务
 * @author luvpomelo
 * @description 针对表【user(用户)】的数据库操作Service
 * @createDate 2024-12-25 15:30:13
 */

public interface UserService extends IService<User> {
    /**
     * 用户注释
     *
     * @param userAccount 用户账号
     * @param userPassword 用户密码
     * @param checkPassword 校验密码
     * @param homeCode 家庭编号
     * @return 新用户id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword, String homeCode);

    /**
     * 用户登录
     *
     * @param userAccount  用户账户
     * @param userPassword 用户密码
     * @param request
     * @return 脱敏后的用户信息
     */
    User userLogin(String userAccount, String userPassword, HttpServletRequest request);

    User getSafetyUser(User originUser);

    /**
     * 用户注销
     *
     * @param request
     * @return
     */
    int userLogout(HttpServletRequest request);

    /**
     * 根据标签搜索用户
     * @param tagNameList
     * @return
     */
    List<User> searchUsersByTags(List<String> tagNameList);

    /**
     * 更新用户信息
     * @param user
     * @param loginUser
     * @return
     */
    int updateUser(User user, User loginUser);

    /**
     * 获取当前登录用户信息
     * @param request
     * @return
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 判断当前用户是否为管理员
     * @param request
     * @return
     */
    boolean isAdmin(HttpServletRequest request);

    /**
     * 判断当前用户是否为管理员
     * @param loginUser
     * @return
     */
    boolean isAdmin(User loginUser);

    /**
     * 根据用户标签匹配用户
     * @param num
     * @param loginUser
     * @return
     */
    List<User> matchUsers(long num, User loginUser);
}
