package com.ly.usercenterbackendmaster.service;
import com.ly.usercenterbackendmaster.model.domain.User;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 用户服务测试
 *
 */
@SpringBootTest
class UserServiceTest {

    @Resource
    private UserService userService;

    /**
     * 测试添加用户
     */
    @Test
    public void testAddUser() {
        User user = new User();
        user.setUsername("cat");
        user.setUserAccount("000");
        user.setAvatarUrl("https://q9.itc.cn/q_70/images03/20240319/3a4f1b7c6675435d8d5f8248fde8ad07.png");
        user.setGender(0);
        user.setUserPassword("123456");
        user.setPhone("12345678912");
        user.setEmail("1234567890@qq.com");
        boolean result = userService.save(user);
        System.out.println(user.getId());
        Assertions.assertTrue(result);
    }

    /**
     * 测试用户注册
     */
    @Test
    void userRegister() {
        String userAccount = "dog";
        String userPassword = "";
        String checkPassword = "12321";
        String homeCode = "1";
        long result = userService.userRegister(userAccount, userPassword, checkPassword, homeCode);
        Assertions.assertEquals(-1, result);

        userAccount = "a";
        result = userService.userRegister(userAccount, userPassword, checkPassword, homeCode);
        Assertions.assertEquals(-1, result);

        userAccount = "dog";
        userPassword = "12321";
        result = userService.userRegister(userAccount, userPassword, checkPassword, homeCode);
        Assertions.assertEquals(-1, result);

        userAccount = "dog,cat";
        userPassword = "123456";
        result = userService.userRegister(userAccount, userPassword, checkPassword, homeCode);
        Assertions.assertEquals(-1, result);

        checkPassword = "123321";
        result = userService.userRegister(userAccount, userPassword, checkPassword, homeCode);
        Assertions.assertEquals(-1, result);

        userAccount = "000";
        checkPassword = "123456";
        result = userService.userRegister(userAccount, userPassword, checkPassword, homeCode);
        Assertions.assertEquals(-1, result);

        userAccount = "001";
        result = userService.userRegister(userAccount, userPassword, checkPassword, homeCode);
        Assertions.assertTrue(result > 0);
    }

    @Test
    public void testSearchUsersByTags() {
        List<String> tagNameList = Arrays.asList("法语", "汉语言");
        List<User> userList = userService.searchUsersByTags(tagNameList);
        Assertions.assertNotNull(userList);
    }
}