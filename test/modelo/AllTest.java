package test.modelo;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;

@Suite
@SelectClasses({
    RateroTest.class,
    RicoTest.class,
})
class MiSuiteTest {}