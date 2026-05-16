package com.ioc.services.impl;

import com.ioc.constants.Constants;
import com.ioc.exceptions.ClassLocationException;
import com.ioc.services.ClassLocator;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class ClassLocatorDir implements ClassLocator {

    private static final String INVALID_DIRECTORY_MSG = "invalid directory'%s";

    private Set<Class<?>> locatedClasses;

    public ClassLocatorDir() {
        this.locatedClasses=new HashSet<>();
    }

    @Override
    public Set<Class<?>> locate(String directory) throws ClassLocationException {
        this.locatedClasses.clear();
        File file=new File(directory);
        checkDir(file,directory);
        try {
            for (File child : file.listFiles()) {
                this.scanDir(child, "");
            }
        }catch (ClassNotFoundException e){
            throw new ClassLocationException(e.getMessage(),e);
        }
        return this.locatedClasses;
    }

    private void checkDir(File file, String directory){
        if (!file.isDirectory()){
            throw new ClassLocationException(String.format(INVALID_DIRECTORY_MSG,directory));
        }
    }

    private void scanDir(File file,String packageName) throws ClassNotFoundException{
        if (file.isDirectory()){
            packageName+= file.getName()+".";
            for (File child:file.listFiles()){
                this.scanDir(child,packageName);
            }
        }else{
            if(!file.getName().endsWith(Constants.JAVA_BIN_EXT)){
                return;
            }
            final String className=packageName+file.getName().replace(Constants.JAVA_BIN_EXT, "");
            this.locatedClasses.add(Class.forName(className));
        }
    }
}
