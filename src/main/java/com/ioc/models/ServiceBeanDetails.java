package com.ioc.models;

import java.lang.reflect.Method;

public class ServiceBeanDetails<T> extends ServiceDetails{

    private final Method originMethod;

    private final ServiceDetails<?> rootServiceDetails;

    public ServiceBeanDetails(Class<T> beanType, Method originMethod, ServiceDetails<?> rootServiceDetails) {
        this.setServiceType(beanType);
        this.setBeans(new Method[0]);
        this.originMethod = originMethod;
        this.rootServiceDetails = rootServiceDetails;
    }

    public Method getOriginMethod() {
        return originMethod;
    }

    public ServiceDetails<?> getRootServiceDetails() {
        return rootServiceDetails;
    }
}
