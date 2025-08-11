package com.ly.usercenterbackendmaster.once;

import com.ly.usercenterbackendmaster.mapper.UserMapper;
import com.ly.usercenterbackendmaster.model.domain.User;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;

@Component
public class InsertUsers {
    @Resource
    private UserMapper userMapper;

    /**
     * 批量插入用户
     */
    public void doInsertUsers() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        final long InsertNumber = 100L;
        for (int i = 0; i < InsertNumber; i++) {
            User user = new User();
            user.setUsername("玄离" + (i + 1));
            user.setUserAccount("10" + (i + 1));
            user.setAvatarUrl("https://img1.baidu.com/it/u=2237637839,3637367930&fm=253&fmt=auto&app=120&f=JPEG?w=500&h=514");
            user.setGender(1);
            user.setUserPassword("faba786bf3943da9529a3a2217aceffe");
            user.setPhone("19289602790");
            user.setEmail("9277301926@qq.com");
            user.setUserStatus(0);
            user.setUserRole(0);
            user.setHomeCode("10" + (i + 1));
            user.setTags("[\"音乐\"]");
            user.setProfile("音乐陶冶情操");
//            userMapper.insert(user);
        }
        stopWatch.stop();
        System.out.println("插入" + InsertNumber + "条数据耗时：" + stopWatch.getTotalTimeMillis() + "ms");
    }
}
