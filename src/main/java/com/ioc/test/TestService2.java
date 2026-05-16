package com.ioc.test;

import com.ioc.annotations.*;

@Service
public class TestService2 {

    private final TestService1 testService1;


    public TestService2(TestService1 testService1) {
        this.testService1 = testService1;

    }


    @PostConstruct
    private void init(){
        System.out.println("s2 intited");
    }

    @PreDestroy
    public String dest(){
        return null;
    }

    @Bean
    public TestService3 testService3(){
        return new TestService3();
    }
}
