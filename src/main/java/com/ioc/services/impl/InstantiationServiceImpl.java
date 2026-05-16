package com.ioc.services.impl;

import com.ioc.config.configurations.InstantiationConfiguration;
import com.ioc.exceptions.InstantiationException;
import com.ioc.models.EnqueuedServiceDetails;
import com.ioc.models.ServiceBeanDetails;
import com.ioc.models.ServiceDetails;
import com.ioc.services.InstantiationService;
import com.ioc.services.ObjectInstantiationService;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

public class InstantiationServiceImpl implements InstantiationService {

    private static final String MAX_ITERATION_EXCEEDED = "Max iterations reached. Current iteration: '%s;.";
    private static final String NO_CONSTRUCTOR_PARAM_MSG = "Could not create instance of '%s' . parameter '%s' implementation because not found .";
    private final InstantiationConfiguration instantiationConfiguration;

    private final ObjectInstantiationService objectInstantiationService;

    private final LinkedList<EnqueuedServiceDetails> enDetailsLinkedList;

    private final List<Class<?>> availableClasses;

    private final List<ServiceDetails<?>> instantiatedServices;

    public InstantiationServiceImpl(InstantiationConfiguration instantiationConfiguration, ObjectInstantiationService objectInstantiationService) {
        this.instantiationConfiguration = instantiationConfiguration;
        this.objectInstantiationService = objectInstantiationService;
        this.enDetailsLinkedList = new LinkedList<>();
        this.availableClasses = new ArrayList<>();
        this.instantiatedServices=new ArrayList<>();
    }

    @Override
    public List<ServiceDetails<?>> instantiateServiceAndBeans(Set<ServiceDetails<?>> mappedServices) throws InstantiationException {
        this.init(mappedServices);
        checkMissingServices(mappedServices);
        int count=0;
        int maxIterationsCount=this.instantiationConfiguration.getMaxIterations();
        while(!this.enDetailsLinkedList.isEmpty()){
            if(count>this.instantiationConfiguration.getMaxIterations()){
                throw new InstantiationException(String.format(MAX_ITERATION_EXCEEDED,maxIterationsCount));
            }
          EnqueuedServiceDetails enqueuedServiceDetails=this.enDetailsLinkedList.removeFirst();
            if(enqueuedServiceDetails.isResolved()){
               ServiceDetails<?> serviceDetails=enqueuedServiceDetails.getServiceDetails();
               Object[] dependenciesInstances=enqueuedServiceDetails.getDependenciesInstances();
                this.objectInstantiationService.createInstance(serviceDetails,dependenciesInstances);
                this.registerInstantiatedServiceDetails(serviceDetails);
                this.registerBeans(serviceDetails);
            }else{
                this.enDetailsLinkedList.addLast(enqueuedServiceDetails);
                count++;
            }
        }
        return this.instantiatedServices;
    }

    private void init(Set<ServiceDetails<?>> set) {
        this.enDetailsLinkedList.clear();
        this.availableClasses.clear();
        this.instantiatedServices.clear();
        for (ServiceDetails<?> serviceDetails : set) {
            this.enDetailsLinkedList.add(new EnqueuedServiceDetails(serviceDetails));
            this.availableClasses.add(serviceDetails.getServiceType());
            this.availableClasses.addAll(
                    Arrays.stream(serviceDetails.getBeans())
                    .map(Method::getReturnType)
                    .collect(Collectors.toList())
            );
        }
    }

    private void checkMissingServices(Set<ServiceDetails<?>> mappedServices) throws InstantiationException{
       for (ServiceDetails<?> serviceDetails:mappedServices){
            for (Class<?> parameterType : serviceDetails.getTargetConstructor().getParameterTypes()) {
                if (!isAssignableTypePresent(parameterType)) {
                    throw new InstantiationException(String.format(NO_CONSTRUCTOR_PARAM_MSG, serviceDetails.getServiceType().getName(), parameterType.getName()));
                }
            }
        }
    }

    private boolean isAssignableTypePresent(Class<?> clazz) {
        for (Class<?> availableClass : this.availableClasses) {
            if (availableClass.isAssignableFrom(clazz)) {
                return true;
            }
        }
        return false;
    }
    
    private void registerBeans(ServiceDetails<?> serviceDetails) {
        for(Method beanMethod:serviceDetails.getBeans()){
            ServiceBeanDetails<?> beanDetails=new ServiceBeanDetails<>(beanMethod.getReturnType(), beanMethod,serviceDetails);
            this.objectInstantiationService.createBeanInstance(beanDetails);
            this.registerInstantiatedServiceDetails(beanDetails);
        }
    }
    
    private void registerInstantiatedServiceDetails(ServiceDetails<?> serviceDetails) {
        if(! (serviceDetails instanceof ServiceBeanDetails)){
            this.updateDependantServices(serviceDetails);
        }
        this.instantiatedServices.add(serviceDetails);
        for (EnqueuedServiceDetails enqueuedServiceDetails : this.enDetailsLinkedList) {
            if(enqueuedServiceDetails.isDependencyRequired(serviceDetails.getServiceType())){
                enqueuedServiceDetails.addDependencyInstance(serviceDetails.getInstance());
            }
        }
    }

    private void updateDependantServices(ServiceDetails<?> newServiceDetails) {
        for (Class<?> parameterType : newServiceDetails.getTargetConstructor().getParameterTypes()) {
            for (ServiceDetails<?> insServiceDetails : this.instantiatedServices) {
                if (parameterType.isAssignableFrom(insServiceDetails.getServiceType())) {
                    insServiceDetails.addDependantService(newServiceDetails);
                }
            }
        }
    }
}
