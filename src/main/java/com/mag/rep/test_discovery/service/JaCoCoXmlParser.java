package com.mag.rep.test_discovery.service;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.springframework.stereotype.Component;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.HashMap;

@Component
public class JaCoCoXmlParser {
    public Map<String, LineCoverage> parse(Path report) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        var document = factory.newDocumentBuilder().parse(report.toFile());
        Map<String, Map<Integer, LineStatus>> sourceLines = parseSourceLines(document);
        NodeList classes = document.getElementsByTagName("class");
        Map<String, LineCoverage> coverage = new LinkedHashMap<>();
        for (int index = 0; index < classes.getLength(); index++) {
            Element classElement = (Element) classes.item(index);
            String className = classElement.getAttribute("name").replace('/', '.');
            Element lineCounter = directLineCounter(classElement);
            if (lineCounter == null) {
                continue;
            }
            int covered = Integer.parseInt(lineCounter.getAttribute("covered"));
            int missed = Integer.parseInt(lineCounter.getAttribute("missed"));
            String packageName = packageName(classElement);
            String sourceFilename = classElement.getAttribute("sourcefilename");
            if (sourceFilename.isBlank()) {
                sourceFilename = className.substring(className.lastIndexOf('.') + 1)
                    .replaceAll("\\$.*$", "") + ".java";
            }
            String sourceKey = packageName.isBlank()
                ? sourceFilename : packageName + "." + sourceFilename;
            coverage.put(className, new LineCoverage(
                covered, missed, sourceLines.getOrDefault(sourceKey, Map.of())
            ));
        }
        return coverage;
    }

    private Map<String, Map<Integer, LineStatus>> parseSourceLines(org.w3c.dom.Document document) {
        Map<String, Map<Integer, LineStatus>> result = new HashMap<>();
        NodeList sourceFiles = document.getElementsByTagName("sourcefile");
        for (int index = 0; index < sourceFiles.getLength(); index++) {
            Element sourceFile = (Element) sourceFiles.item(index);
            if (!(sourceFile.getParentNode() instanceof Element packageElement)) {
                continue;
            }
            String packageName = packageElement.getAttribute("name").replace('/', '.');
            String sourceName = sourceFile.getAttribute("name");
            String key = packageName.isBlank() ? sourceName : packageName + "." + sourceName;
            Map<Integer, LineStatus> lines = new HashMap<>();
            NodeList children = sourceFile.getChildNodes();
            for (int childIndex = 0; childIndex < children.getLength(); childIndex++) {
                Node child = children.item(childIndex);
                if (child instanceof Element line && "line".equals(line.getTagName())) {
                    int number = Integer.parseInt(line.getAttribute("nr"));
                    int missed = Integer.parseInt(line.getAttribute("mi"));
                    int covered = Integer.parseInt(line.getAttribute("ci"));
                    lines.put(number, new LineStatus(covered, missed));
                }
            }
            result.put(key, lines);
        }
        return result;
    }

    private String packageName(Element classElement) {
        Node parent = classElement.getParentNode();
        return parent instanceof Element packageElement
            ? packageElement.getAttribute("name").replace('/', '.')
            : "";
    }

    private Element directLineCounter(Element classElement) {
        NodeList children = classElement.getChildNodes();
        for (int index = 0; index < children.getLength(); index++) {
            Node child = children.item(index);
            if (child instanceof Element element
                && "counter".equals(element.getTagName())
                && "LINE".equals(element.getAttribute("type"))) {
                return element;
            }
        }
        return null;
    }

    public record LineCoverage(int covered, int missed, Map<Integer, LineStatus> lines) {
        public int total() {
            return covered + missed;
        }

        public double ratio() {
            return total() == 0 ? 0.0 : (double) covered / total();
        }
    }

    public record LineStatus(int coveredInstructions, int missedInstructions) {
        public boolean isExecutable() {
            return coveredInstructions + missedInstructions > 0;
        }

        public boolean isCovered() {
            return coveredInstructions > 0;
        }
    }
}
