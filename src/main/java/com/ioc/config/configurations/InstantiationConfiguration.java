package com.ioc.config.configurations;

import com.ioc.config.BaseSubConfig;
import com.ioc.config.MagicConfig;
import com.ioc.constants.Constants;

public class InstantiationConfiguration extends BaseSubConfig {

    private int maxIterations;

    public InstantiationConfiguration(MagicConfig parentConfig) {
        super(parentConfig);
        this.maxIterations= Constants.MAX_INSTANCE_ITERATIONS;
    }

    public InstantiationConfiguration setMaxIterations(int maxIterations){
        this.maxIterations=maxIterations;
        return this;
    }

    public int getMaxIterations(){
        return this.maxIterations;
    }

}
