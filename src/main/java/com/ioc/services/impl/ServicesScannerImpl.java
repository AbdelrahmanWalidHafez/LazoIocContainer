package com.ioc.services.impl;

import com.ioc.annotations.*;
import com.ioc.config.configurations.CustomAnnotationsConfig;
import com.ioc.models.ServiceDetails;
import com.ioc.services.ServiceScanner;
import com.ioc.utils.ServiceDetailsConstructorComparator;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class ServicesScannerImpl implements ServiceScanner {

    private final CustomAnnotationsConfig config;

    private final ServiceDetailsConstructorComparator constructorComparator;

    public ServicesScannerImpl(CustomAnnotationsConfig config) {
        this.config = config;
        this.constructorComparator=new ServiceDetailsConstructorComparator();
        this.init();
    }

    @Override
    public Set<ServiceDetails<?>> mapServices(Set<Class<?>> locatedClasses) {
        final Set<ServiceDetails<?>> serviceDetailsStore=new HashSet<>();
        final Set<Class<?extends Annotation>>customServiceAnnotations=this.config.getCustomServiceAnnotations();
        for (Class<?> clazz:locatedClasses){
            if(clazz.isInterface()){
                continue;
            }
            for (Annotation annotation : clazz.getAnnotations()) {
                if(customServiceAnnotations.contains(annotation.annotationType())){
                    ServiceDetails<?> serviceDetails=new ServiceDetails(
                            clazz,
                            annotation,
                            this.findAppropriateConstructor(clazz),
                            this.findVoidMethodWith0ParamsAndAnnotations(PostConstruct.class,clazz),
                            this.findVoidMethodWith0ParamsAndAnnotations(PreDestroy.class,clazz),
                            this.findBeans(clazz)
                    );
                    serviceDetailsStore.add(serviceDetails);
                    break;
                }
            }
        }
        return serviceDetailsStore.stream().sorted(constructorComparator).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Constructor<?> findAppropriateConstructor(Class<?> clazz){
        for (Constructor<?>ctr:clazz.getDeclaredConstructors()){
            if(ctr.isAnnotationPresent(Inject.class)){
                ctr.setAccessible(true);
                return ctr;
            }
        }
        return clazz.getConstructors()[0];
    }

    private Method findVoidMethodWith0ParamsAndAnnotations(Class<? extends Annotation> annotation, Class<?> clazz){
        for (Method method:clazz.getDeclaredMethods()){
            if(method.getParameterCount()!=0||(method.getReturnType()!=void.class&&method.getReturnType()!=Void.class
            )||!method.isAnnotationPresent(annotation)){
                continue;
            }
            method.setAccessible(true);
            return method;
        }
        return null;
    }

    private Method[] findBeans(Class<?> clazz){
         final Set<Class<?extends Annotation>>beanAnnotations=this.config.getCustomBeanAnnotations();
         final Set<Method>beanMethods=new HashSet<>();
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.getParameterCount()!=0||method.getReturnType()==void.class||method.getReturnType()==Void.class){
                continue;
            }
            for (Class<?extends Annotation> beanAnnotation : beanAnnotations) {
                if(method.isAnnotationPresent(beanAnnotation)){
                    method.setAccessible(true);
                    beanMethods.add(method);
                    break;
                }
            }
        }
        return beanMethods.toArray(Method[]::new);
    }

    private void init(){
        this.config.getCustomBeanAnnotations().add(Bean.class);
        this.config.getCustomServiceAnnotations().add(Service.class);
    }
}
