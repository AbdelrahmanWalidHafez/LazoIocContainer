package com.ioc.services;

import com.ioc.models.Directory;

public interface DirectoryResolver {

    Directory resolve(Class<?> startupClass);
}
