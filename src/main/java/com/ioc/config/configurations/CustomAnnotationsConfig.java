package com.ioc.config.configurations;

import com.ioc.config.BaseSubConfig;
import com.ioc.config.MagicConfig;

import java.lang.annotation.Annotation;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CustomAnnotationsConfig extends BaseSubConfig {

    private final Set<Class<?extends Annotation>> customServiceAnnotations;

    private final Set<Class<?extends Annotation>> customBeanAnnotations;

    public CustomAnnotationsConfig(MagicConfig parentConfig) {
        super(parentConfig);
        this.customServiceAnnotations=new HashSet<>();
        this.customBeanAnnotations=new HashSet<>();
    }

    public CustomAnnotationsConfig addCustomServiceAnnotation(Class<?extends Annotation> annotation){
        this.customServiceAnnotations.add(annotation);
        return this;
    }

    public CustomAnnotationsConfig addCustomServiceAnnotations(Class<?extends Annotation>...annotations){
        this.customServiceAnnotations.addAll(List.of(annotations));
        return this;
    }

    public CustomAnnotationsConfig addCustomBeanAnnotation(Class<?extends Annotation> annotation){
        this.customBeanAnnotations.add(annotation);
        return this;
    }

    public CustomAnnotationsConfig addCustomBeanAnnotations(Class<?extends Annotation>...annotations){
        this.customBeanAnnotations.addAll(List.of(annotations));
        return this;
    }

    public Set<Class<? extends Annotation>> getCustomServiceAnnotations() {
        return customServiceAnnotations;
    }

    public Set<Class<? extends Annotation>> getCustomBeanAnnotations() {
        return customBeanAnnotations;
    }
}
