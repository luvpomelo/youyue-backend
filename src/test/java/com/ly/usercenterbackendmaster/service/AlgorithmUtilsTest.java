package com.ly.usercenterbackendmaster.service;

import com.ly.usercenterbackendmaster.utils.AlgorithmUtils;
import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@SpringBootTest
public class AlgorithmUtilsTest {

    @Test
    public void testCompareTags() {
        List<String> tagList1 = Arrays.asList("麻将", "18", "男");
        List<String> tagList2 = Arrays.asList("摄影", "20", "女");
        List<String> tagList3 = Arrays.asList("画画", "18", "女");
        int score1 = AlgorithmUtils.minDistance(tagList1, tagList2);
        int score2 = AlgorithmUtils.minDistance(tagList1, tagList3);
        System.out.println(score1); // 3
        System.out.println(score2); // 2
    }
}
