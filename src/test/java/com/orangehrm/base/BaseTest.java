package com.orangehrm.base;

import com.orangehrm.driver.DriverFactory;
import com.orangehrm.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        log.info("-> {} [thread: {}]", method.getName(), Thread.currentThread().getName());
        DriverManager.setDriver(DriverFactory.create());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(Method method) {
        try {
            log.info("<- {} finished", method.getName());
        } finally {
            DriverManager.unload();
        }
    }
}
