package com.mag.rep.test_discovery.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JaCoCoXmlParserTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void readsClassLevelLineCountersWithoutOverwritingThemWithMethodCounters() throws Exception {
        Path report = temporaryDirectory.resolve("jacoco.xml");
        Files.writeString(report, """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE report PUBLIC "-//JACOCO//DTD Report 1.1//EN" "report.dtd">
            <report name="coverage">
              <package name="example">
                <class name="example/Calculator" sourcefilename="Calculator.java">
                  <method name="add" desc="(II)I" line="4">
                    <counter type="LINE" missed="0" covered="1"/>
                  </method>
                  <counter type="LINE" missed="7" covered="3"/>
                </class>
                <sourcefile name="Calculator.java">
                  <line nr="4" mi="0" ci="1" mb="0" cb="1"/>
                  <line nr="5" mi="1" ci="0" mb="0" cb="0"/>
                </sourcefile>
              </package>
            </report>
            """);

        JaCoCoXmlParser.LineCoverage result =
            new JaCoCoXmlParser().parse(report).get("example.Calculator");

        assertEquals(3, result.covered());
        assertEquals(7, result.missed());
        assertEquals(0.3, result.ratio(), 0.000001);
        assertEquals(true, result.lines().get(4).isCovered());
        assertEquals(false, result.lines().get(5).isCovered());
    }
}
