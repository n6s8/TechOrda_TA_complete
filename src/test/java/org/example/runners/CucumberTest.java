package org.example.runners;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * JUnit 4 Cucumber test runner.
 *
 * Features location: src/test/resources/org/example/features/
 * Step definitions: src/main/java/org/example/stepdefinitions/
 *
 * Run all tests:    ./gradlew test
 * Run headlessly:   ./gradlew test -Dheadless=true   (default)
 * Run with UI:      ./gradlew test -Dheadless=false
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "classpath:org/example/features",
        glue = "org.example.stepdefinitions",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        },
        monochrome = true
)
public class CucumberTest {
}
