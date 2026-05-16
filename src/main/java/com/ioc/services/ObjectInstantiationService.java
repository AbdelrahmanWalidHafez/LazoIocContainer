package com.ioc.services;

import com.ioc.exceptions.BeanCreationException;
import com.ioc.exceptions.InstantiationException;
import com.ioc.exceptions.PreDestroyException;
import com.ioc.models.ServiceBeanDetails;
import com.ioc.models.ServiceDetails;

public interface ObjectInstantiationService {

    void createInstance(ServiceDetails<?> serviceDetails,Object... constructorParms) throws InstantiationException;

    void createBeanInstance(ServiceBeanDetails<?> beanDetails)throws BeanCreationException;

    void destroyInstance(ServiceDetails<?> serviceDetails)throws PreDestroyException;
}
