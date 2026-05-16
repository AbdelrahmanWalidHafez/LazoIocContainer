package com.ioc.services.impl;

import com.ioc.constants.Constants;
import com.ioc.exceptions.ClassLocationException;
import com.ioc.services.ClassLocator;

import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ClassLocatorJar implements ClassLocator {

    @Override
    public Set<Class<?>> locate(String directory) throws ClassLocationException {
      final Set<Class<?>> locatedClasses=new HashSet<>();
        try {
            JarFile jarFile=new JarFile(new File(directory));
            Enumeration<JarEntry> entries=jarFile.entries();
            while(entries.hasMoreElements()){
                JarEntry jarEntry=entries.nextElement();
                if (!jarEntry.getName().endsWith(Constants.JAVA_BIN_EXT)){
                    continue;
                }
                final String className=getClassName(jarEntry);
                    locatedClasses.add(Class.forName(className));
            }
        } catch (IOException | ClassNotFoundException  e) {
            throw new ClassLocationException(e.getMessage(),e);
        }
        return locatedClasses;
    }

    private String getClassName(JarEntry jarEntry){
        return jarEntry.getName()
                .replace(Constants.JAVA_BIN_EXT, "")
                .replaceAll("\\\\" , ".")
                .replaceAll("/",".");
    }
}
