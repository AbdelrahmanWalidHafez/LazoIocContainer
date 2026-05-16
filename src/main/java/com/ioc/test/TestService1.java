package com.ioc.test;

import com.ioc.annotations.Bean;
import com.ioc.annotations.PostConstruct;
import com.ioc.annotations.Service;

@CustomAnno
public class TestService1 {



    public TestService1() {

    }

    @PostConstruct
    public void init(){
        System.out.println("s1 inited");
    }

    @CustomBean
    public ModelMapper modelMapper(){
        return new ModelMapper();
    }
}
