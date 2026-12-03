package io.github.ygrip.testara.varar.example;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("varar")
@SelectDirectories(".")
public class RunVararTest {}
