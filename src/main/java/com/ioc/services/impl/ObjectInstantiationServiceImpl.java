package com.ioc.services.impl;

import com.ioc.exceptions.BeanCreationException;
import com.ioc.exceptions.PostConstructException;
import com.ioc.exceptions.PreDestroyException;
import com.ioc.models.ServiceBeanDetails;
import com.ioc.models.ServiceDetails;
import com.ioc.services.ObjectInstantiationService;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ObjectInstantiationServiceImpl implements ObjectInstantiationService {

    private static final String INVALID_PARAMETERS_COUNT_MSG ="Invalid parameters count for '%'." ;

    @Override
    public void createInstance(ServiceDetails<?> serviceDetails, Object... constructorParms) throws com.ioc.exceptions.InstantiationException {
        Constructor<?> targetConstructor=serviceDetails.getTargetConstructor();
        checkConstructor(targetConstructor,serviceDetails,constructorParms);
        try {
            Object instance=targetConstructor.newInstance(constructorParms);
            serviceDetails.setInstance(instance);
            this.invokePostConstruct(serviceDetails);
        } catch (IllegalAccessException |InvocationTargetException|InstantiationException e) {
            throw new com.ioc.exceptions.InstantiationException(e.getMessage(),e);
        }
    }


    @Override
    public void createBeanInstance(ServiceBeanDetails<?> beanDetails) throws BeanCreationException {
        Method originMethod=beanDetails.getOriginMethod();
        Object rootInstance=beanDetails.getRootServiceDetails().getInstance();
        try {
            Object instance=originMethod.invoke(rootInstance);
            beanDetails.setInstance(instance);
        } catch (IllegalAccessException|InvocationTargetException e) {
            throw new BeanCreationException(e.getMessage(),e);
        }
    }

    @Override
    public void destroyInstance(ServiceDetails<?> serviceDetails) throws PreDestroyException {
        if(serviceDetails.getPreDestroyMethod()!=null) {
            try {
                serviceDetails.getPreDestroyMethod().invoke(serviceDetails.getInstance());
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new PreDestroyException(e.getMessage());
            }
        }
        serviceDetails.setInstance(null);
    }

    private void checkConstructor(Constructor<?> targetConstructor, ServiceDetails<?> serviceDetails, Object... constructorParms) throws com.ioc.exceptions.InstantiationException {
        if(constructorParms.length!=targetConstructor.getParameterCount()){
            throw new com.ioc.exceptions.InstantiationException(String.format(INVALID_PARAMETERS_COUNT_MSG,serviceDetails.getServiceType().getName()));
        }
    }

    private void invokePostConstruct(ServiceDetails<?> serviceDetails) throws PostConstructException {
        Method postConstructMethod=serviceDetails.getPostConstructMethod();
        if(postConstructMethod==null){
            return;
        }
        try {
            postConstructMethod.invoke(serviceDetails.getInstance());
        } catch (IllegalAccessException|InvocationTargetException e) {
            throw new PostConstructException(e.getMessage(),e);
        }
    }
}
