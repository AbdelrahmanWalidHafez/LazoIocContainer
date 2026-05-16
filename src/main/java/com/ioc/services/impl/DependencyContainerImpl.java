package com.ioc.services.impl;

import com.ioc.exceptions.AlreadyInitException;
import com.ioc.models.ServiceBeanDetails;
import com.ioc.models.ServiceDetails;
import com.ioc.services.DependencyContainer;
import com.ioc.services.InstantiationService;
import com.ioc.services.ObjectInstantiationService;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class DependencyContainerImpl implements DependencyContainer {

    private static final String ALREADY_AWAKE_MSG ="Container is already initialized." ;

    private boolean isAwake;

    private List<ServiceDetails<?>> servicesAndBeans;

    private ObjectInstantiationService instantiationService;


    public DependencyContainerImpl() {
        this.isAwake=false;
    }

    @Override
    public void init(List<ServiceDetails<?>> serviceAndBeans, ObjectInstantiationService instantiationService) throws AlreadyInitException {
        if(this.isAwake){
            throw new AlreadyInitException(ALREADY_AWAKE_MSG);
        }
        this.servicesAndBeans=serviceAndBeans;
        this.instantiationService=instantiationService;
        this.isAwake=true;
    }

    @Override
    public <T> void reload(ServiceDetails<T> serviceDetails, boolean reloadDependantServices) {
        this.instantiationService.destroyInstance(serviceDetails);
        this.handleReload(serviceDetails);
        if(reloadDependantServices){
            for (ServiceDetails<?> dependantService : serviceDetails.getDependantServices()) {
                this.reload(dependantService, true);
            }
        }
    }

    @Override
    public <T> T reload(T serviceClass) {
        return this.reload(serviceClass,false);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T reload(T service, boolean reloadDependantServices) {
        ServiceDetails<T> serviceDetails = (ServiceDetails<T>) this.getServiceDetails(service.getClass());
        if(serviceDetails==null){
            return null;
        }
        this.reload(serviceDetails,reloadDependantServices);
        return serviceDetails.getInstance();
    }

    @Override
    public <T> T getService(Class<T> serviceType) {
        ServiceDetails<T> serviceDetails = this.getServiceDetails(serviceType);
        if (serviceDetails != null) {
            return serviceDetails.getInstance();
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> ServiceDetails<T> getServiceDetails(Class<T> serviceType) {
       return (ServiceDetails<T>) this.servicesAndBeans.stream()
               .filter(
                       serviceDetails -> serviceType.isAssignableFrom(serviceDetails.getServiceType())
               ).findFirst()
               .orElse(null);
    }

    @Override
    public List<ServiceDetails<?>> getServicesByAnnotationsType(Class<? extends Annotation> annotationType) {
        return this.servicesAndBeans.stream()
                .filter(
                        serviceDetails -> serviceDetails
                                .getAnnotation()
                                .annotationType()
                                .equals(annotationType)
                )
                .collect(Collectors.toList());
    }

    @Override
    public List<Object> getAllServices() {
        return this.servicesAndBeans.stream()
                .map(ServiceDetails::getInstance)
                .collect(Collectors.toList());
    }

    @Override
    public List<ServiceDetails<?>> getAllServiceDetails() {
        return Collections.unmodifiableList(this.servicesAndBeans);
    }

    private void handleReload(ServiceDetails<?> serviceDetails){
        if(!(serviceDetails instanceof  ServiceBeanDetails<?>)){
            this.instantiationService.createInstance(serviceDetails, this.collectDependencies(serviceDetails));
        }else {
            this.instantiationService.createBeanInstance((ServiceBeanDetails<?>) serviceDetails);
        }
    }

    private Object[] collectDependencies(ServiceDetails<?>serviceDetails){
        Class<?>[] parameterTypes=serviceDetails.getTargetConstructor().getParameterTypes();
        Object[] dependenciesInstances=new Object[parameterTypes.length];
        for (int i = 0; i <parameterTypes.length ; i++) {
            dependenciesInstances[i]=this.getService(parameterTypes[i]);
        }
        return dependenciesInstances;
    }
}
