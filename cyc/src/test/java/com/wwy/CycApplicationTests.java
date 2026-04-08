package com.wwy;

import com.wwy.utils.SparkManager;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CycApplicationTests {

    @Resource
    private SparkManager sparkManager;


    private final String userInput ="我最近情感遇到问题，你可以鼓励鼓励我吗，给我提供一点建议";

    @Test
    public void testApi() {
//        String result = sparkManager.sendMesToAIUseXingHuo(userInput);
//        System.out.println(result);
    }
}


