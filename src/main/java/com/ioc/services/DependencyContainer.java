package com.ioc.services;

import com.ioc.exceptions.AlreadyInitException;
import com.ioc.models.ServiceDetails;

import java.lang.annotation.Annotation;
import java.util.List;

public interface DependencyContainer {

    void init(List<ServiceDetails<?>> serviceAndBeans,ObjectInstantiationService instantiationService) throws AlreadyInitException;

    <T> void reload(ServiceDetails<T> serviceDetails,boolean reloadDependantServices);

    <T> T reload( T serviceClass);

    <T> T reload(T service,boolean reloadDependantServices);

    <T> T getService(Class<T> serviceType);

    <T> ServiceDetails<T> getServiceDetails(Class<T> serviceType);

    List<ServiceDetails<?>> getServicesByAnnotationsType(Class<? extends Annotation> annotationType);

    List<Object> getAllServices();

    List<ServiceDetails<?>> getAllServiceDetails();

}
