package com.example.hotel;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "classpath:features",
        glue = "com.example.hotel.steps",
        plugin = {"pretty", "json:build/cucumber/cucumber.json"},
        tags = "not @manual")
public class RunCucumberTest {
}
