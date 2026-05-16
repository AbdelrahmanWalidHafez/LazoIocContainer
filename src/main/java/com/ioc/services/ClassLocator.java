package com.ioc.services;

import com.ioc.exceptions.ClassLocationException;

import java.util.Set;

public interface ClassLocator {

    Set<Class<?>> locate(String directory) throws ClassLocationException;
}
