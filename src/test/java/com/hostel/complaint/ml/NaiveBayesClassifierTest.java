package com.hostel.complaint.ml;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Naive Bayes Classifier Unit Tests")
public class NaiveBayesClassifierTest {

    private MultinomialNaiveBayesClassifier classifier;

    @BeforeEach
    public void setUp() {
        classifier = new MultinomialNaiveBayesClassifier();
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"Electrical", "Ceiling fan not working speed regulator switch damaged"});
        data.add(new String[]{"Electrical", "Tube light fused power board spark current"});
        data.add(new String[]{"Plumbing", "Water leakage bathroom tap pipe blocked washbasin"});
        data.add(new String[]{"Plumbing", "Drainage clogged toilet flush water leaking"});
        data.add(new String[]{"Internet", "Hostel wifi slow disconnected network cannot connect"});
        data.add(new String[]{"Internet", "Router red light authentication portal login slow"});
        data.add(new String[]{"Food", "Hostel dinner food quality poor cold dal rice"});
        data.add(new String[]{"Food", "Mess dining food uncooked stale hygiene issue"});
        classifier.train(data);
    }

    @Test
    @DisplayName("Should accurately classify electrical complaints")
    public void testElectricalClassification() {
        ClassificationResult result = classifier.predict("Fan regulator is broken and switch is sparking");
        assertEquals("Electrical", result.getCategory());
        assertTrue(result.getConfidence() > 0.5, "Confidence should exceed 50%");
    }

    @Test
    @DisplayName("Should accurately classify plumbing complaints")
    public void testPlumbingClassification() {
        ClassificationResult result = classifier.predict("Water is continuously leaking from the bathroom tap");
        assertEquals("Plumbing", result.getCategory());
        assertTrue(result.getConfidence() > 0.5);
    }

    @Test
    @DisplayName("Should accurately classify internet complaints")
    public void testInternetClassification() {
        ClassificationResult result = classifier.predict("Wifi is not connecting and internet speed is slow");
        assertEquals("Internet", result.getCategory());
        assertTrue(result.getConfidence() > 0.5);
    }

    @Test
    @DisplayName("Should accurately classify food grievances")
    public void testFoodClassification() {
        ClassificationResult result = classifier.predict("The hostel mess food is served cold and poor quality");
        assertEquals("Food", result.getCategory());
        assertTrue(result.getConfidence() > 0.5);
    }
}
