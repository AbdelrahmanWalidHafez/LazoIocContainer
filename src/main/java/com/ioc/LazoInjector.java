package com.ioc;

import com.ioc.annotations.Begin;
import com.ioc.annotations.PostConstruct;
import com.ioc.annotations.Service;
import com.ioc.config.MagicConfig;
import com.ioc.models.Directory;
import com.ioc.models.ServiceDetails;
import com.ioc.services.ClassLocator;
import com.ioc.services.DependencyContainer;
import com.ioc.services.InstantiationService;
import com.ioc.services.ServiceScanner;
import com.ioc.services.factory.ClassLocatorFactory;
import com.ioc.services.impl.*;
import com.ioc.test.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;

@Service
public class LazoInjector {

    public static final DependencyContainer dependencyContainer;

    static {
        dependencyContainer=new DependencyContainerImpl();
    }

    private final ContactTest3 testService3;

    private final ModelMapper modelMapper;

    public LazoInjector(TestService3 testService3, ModelMapper modelMapper) {
        this.testService3 = testService3;
        this.modelMapper=modelMapper;
    }

    @PostConstruct
    public void init(){
        System.out.println(testService3.getClass().getName());
        System.out.println(this.modelMapper.map());
    }

    public static void main(String[] args) {
        run(LazoInjector.class,new MagicConfig().customAnnotations().addCustomServiceAnnotation(CustomAnno.class).addCustomBeanAnnotation(CustomBean.class).and());
    }

    public static void run(Class<?> startupClass){
        run(startupClass, new MagicConfig());
    }

    @Begin
    public void begin(){
        System.out.println("im at last");
        dependencyContainer.reload(dependencyContainer.getService(TestService1.class),true);

    }

    public static void run(Class<?> startupClass, MagicConfig config){
        ServiceScanner serviceScanner=new ServicesScannerImpl(config.customAnnotations());
        ObjectInstantiationServiceImpl objectInstantiationService = new ObjectInstantiationServiceImpl();
        InstantiationService instantiationService=new InstantiationServiceImpl(config.instantiationConfiguration(),objectInstantiationService);
        Directory directory=new DirectoryResolverImpl().resolve(startupClass);
        ClassLocator classLocator= ClassLocatorFactory.getLocator(directory.getDirectoryType());
        Set<Class<?>>locatedClasses=classLocator.locate(directory.getDirectory());
        Set<ServiceDetails<?>>mServiceDetails=serviceScanner.mapServices(locatedClasses);
        List<ServiceDetails<?>> serviceDetailsList=instantiationService.instantiateServiceAndBeans(mServiceDetails);
        dependencyContainer.init(serviceDetailsList,objectInstantiationService);
        beginInjection(startupClass);
    }

    private static void beginInjection(Class<?> startupClass){
        ServiceDetails<?> service = dependencyContainer.getServiceDetails(startupClass);
        for (Method m : service.getServiceType().getDeclaredMethods()) {
            if (m.getParameterCount()!=0||(m.getReturnType()!=void.class&&m.getReturnType()!=Void.class)||!m.isAnnotationPresent(Begin.class)){continue;}
            m.setAccessible(true);
            try {
                m.invoke(service.getInstance());
            } catch (IllegalAccessException|InvocationTargetException e) {
                throw new RuntimeException(e);
            }
            return;
        }
    }
}
