package com.ioc.services;

import com.ioc.exceptions.InstantiationException;
import com.ioc.models.ServiceBeanDetails;
import com.ioc.models.ServiceDetails;

import java.util.List;
import java.util.Set;

public interface InstantiationService {
    List<ServiceDetails<?>> instantiateServiceAndBeans(Set<ServiceDetails<?>> mappedServices)throws InstantiationException;
}
