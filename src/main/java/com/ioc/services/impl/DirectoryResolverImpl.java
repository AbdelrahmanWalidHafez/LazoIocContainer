package com.ioc.services.impl;

import com.ioc.enums.DirectoryType;
import com.ioc.models.Directory;
import com.ioc.services.DirectoryResolver;

import java.io.File;

public class DirectoryResolverImpl implements DirectoryResolver {

    private static final String JAR_FILE_EXTENSION=".jar";

    @Override
    public Directory resolve(Class<?> startupClass) {
       final String directory=this.getDirectory(startupClass);
       return new Directory(directory,this.getDirectoryType(directory));
    }

    private String getDirectory(Class<?> clazz){
        return clazz.getProtectionDomain().getCodeSource().getLocation().getFile();
    }

    private DirectoryType getDirectoryType(String directory){
        File file=new File(directory);
        if(!file.isDirectory()&&directory.endsWith(JAR_FILE_EXTENSION)){
            return DirectoryType.JAR_FILE;
        }
        return DirectoryType.DIRECTORY;
    }
}
