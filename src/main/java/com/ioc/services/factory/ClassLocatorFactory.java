package com.ioc.services.factory;

import com.ioc.enums.DirectoryType;
import com.ioc.services.ClassLocator;
import com.ioc.services.impl.ClassLocatorDir;
import com.ioc.services.impl.ClassLocatorJar;

public class ClassLocatorFactory {
    public static ClassLocator getLocator(DirectoryType type) {
        switch (type) {
            case JAR_FILE:
                return new ClassLocatorJar();
            case DIRECTORY:
            default:
                return new ClassLocatorDir();
        }
    }
}
