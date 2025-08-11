package com.ly.usercenterbackendmaster.service;

import com.ly.usercenterbackendmaster.model.domain.User;
import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@SpringBootTest
public class InsertUsersTest {
    @Resource
    private UserService userService;

    //线程设置
    private final ExecutorService executorService = new ThreadPoolExecutor(16,
            1000, 10000, TimeUnit.MINUTES, new ArrayBlockingQueue<>(10000));
    /**
     * 批量插入用户(循环插入)
     */
//    @Test
    public void doInsertUsers() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        final int InsertNumber = 100;
        List<User> userList = new ArrayList<>();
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
            userList.add(user);
        }
        userService.saveBatch(userList, 20);
        stopWatch.stop();
        System.out.println("插入" + InsertNumber + "条数据耗时：" + stopWatch.getTotalTimeMillis() + "ms");
    }

    /**
     * 并发批量插入用户   100000  耗时： 26830ms
     */
//    @Test
    public void doConcurrencyInsertUser() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        final int INSERT_NUM = 100000;
        // 分十组
        int j = 0;
        //批量插入数据的大小
        int batchSize = 5000;
        List<CompletableFuture<Void>> futureList = new ArrayList<>();
        // i 要根据数据量和插入批量来计算需要循环的次数
        for (int i = 0; i < INSERT_NUM / batchSize; i++) {
            List<User> userList = new ArrayList<>();
            do {
                j++;
                User user = new User();
                user.setUsername("玄离" + (j + 1));
                user.setUserAccount("10" + i + (j + 1));
                user.setAvatarUrl("https://img1.baidu.com/it/u=2237637839,3637367930&fm=253&fmt=auto&app=120&f=JPEG?w=500&h=514");
                user.setGender(1);
                user.setUserPassword("faba786bf3943da9529a3a2217aceffe");
                user.setPhone("19289602790");
                user.setEmail("9277301926@qq.com");
                user.setUserStatus(0);
                user.setUserRole(0);
                user.setHomeCode("10" + i + (i + 1));
                user.setTags("[\"音乐\"]");
                userList.add(user);
            } while (j % batchSize != 0);
            //异步执行 使用CompletableFuture开启异步任务
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                System.out.println("ThreadName：" + Thread.currentThread().getName());
                userService.saveBatch(userList, batchSize);
            }, executorService);
            futureList.add(future);
        }
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[]{})).join();

        stopWatch.stop();
        System.out.println(stopWatch.getLastTaskTimeMillis());
    }
}
