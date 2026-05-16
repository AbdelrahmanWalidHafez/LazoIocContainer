package com.ioc.config;

import com.ioc.config.configurations.CustomAnnotationsConfig;
import com.ioc.config.configurations.InstantiationConfiguration;

public class MagicConfig {

    private final CustomAnnotationsConfig customAnnotationsConfig;

    private final InstantiationConfiguration instantiationConfiguration;

    public MagicConfig() {
        this.customAnnotationsConfig = new CustomAnnotationsConfig(this);
        this.instantiationConfiguration=new InstantiationConfiguration(this);
    }

    public CustomAnnotationsConfig customAnnotations() {
        return this.customAnnotationsConfig;
    }

    public InstantiationConfiguration instantiationConfiguration() {
        return this.instantiationConfiguration;
    }

    public MagicConfig build (){
        return this;
    }
}
