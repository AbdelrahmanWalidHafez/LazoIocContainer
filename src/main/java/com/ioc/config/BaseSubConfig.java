package com.ioc.config;

import com.ioc.config.configurations.CustomAnnotationsConfig;

public abstract class BaseSubConfig {

    private final MagicConfig parentConfig;

    protected BaseSubConfig(MagicConfig parentConfig) {
        this.parentConfig = parentConfig;
    }

    public MagicConfig and() {
        return this.parentConfig;
    }

    public CustomAnnotationsConfig customAnnotations() {
        return this.customAnnotations();
    }

    public MagicConfig build (){
        return this.parentConfig ;
    }
}
