package com.ioc.services;

import com.ioc.models.ServiceDetails;

import java.util.Set;

public interface ServiceScanner {

    Set<ServiceDetails<?>> mapServices(Set<Class<?>> locatedClasses);
}
