//package com.mini.oj;
//
//import com.mini.biz.oj.SimpleRun;
//import com.mini.oj.judge.simple.BmSimpleInput;
//import com.mini.oj.judge.simple.BmSimpleResult;
//import com.mini.web.ModeApplication;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import javax.annotation.Resource;
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * @author zhl
// * @create 2025/5/6 16:28
// */
//@SpringBootTest(classes = ModeApplication.class)
//class TestJudge {
//
//    @Resource
//    private SimpleRun simpleRun;
//
//    @Test
//    void simple() {
//
//        BmSimpleInput bmSimpleInput = new BmSimpleInput();
//        bmSimpleInput.setProblemId(1674795622072352L);
//        bmSimpleInput.setInput("yes");
//        BmSimpleResult bmSimpleResult = simpleRun.singleRun(bmSimpleInput);
//        System.out.println(bmSimpleResult);
//
//
//        List<BmSimpleInput> bmSimpleInputList = new ArrayList<>();
//        // 单选
//        BmSimpleInput bmSimpleInput1 = new BmSimpleInput();
//        bmSimpleInput1.setProblemId(1674795305402400L);
//        bmSimpleInput1.setInput("B");
//        bmSimpleInputList.add(bmSimpleInput1);
//
//        // 多选
//        BmSimpleInput bmSimpleInput2 = new BmSimpleInput();
//        bmSimpleInput2.setProblemId(1674795477368864L);
//        bmSimpleInput2.setInput("C,A");
//        bmSimpleInputList.add(bmSimpleInput2);
//
//        // 判断
//        BmSimpleInput bmSimpleInput3 = new BmSimpleInput();
//        bmSimpleInput3.setProblemId(1674795622072352L);
//        bmSimpleInput3.setInput("yes");
//        bmSimpleInputList.add(bmSimpleInput3);
//
//
//        List<BmSimpleResult> bmSimpleResultList = simpleRun.multipleRun(bmSimpleInputList);
//        System.out.println(bmSimpleResultList);
//
//
//    }
//
//
//}
