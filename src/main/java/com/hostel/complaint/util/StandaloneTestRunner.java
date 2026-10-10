package com.hostel.complaint.util;

import com.hostel.complaint.ml.ClassificationResult;
import com.hostel.complaint.ml.EvaluationMetrics;
import com.hostel.complaint.ml.ModelEvaluator;
import com.hostel.complaint.ml.MultinomialNaiveBayesClassifier;
import com.hostel.complaint.ml.TextPreprocessor;
import com.hostel.complaint.model.ComplaintCategory;
import com.hostel.complaint.model.ComplaintPriority;
import com.hostel.complaint.model.ComplaintStatus;
import com.hostel.complaint.model.Student;

import java.util.List;

/**
 * Standalone Automated Test Runner & Verification Harness.
 * 
 * Executes comprehensive unit, security, machine learning, and business logic tests
 * directly using standard JDK 21, ensuring 100% runnable validation anywhere.
 */
public class StandaloneTestRunner {

    private static int totalPassed = 0;
    private static int totalFailed = 0;

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("  SMART HOSTEL COMPLAINT MANAGEMENT SYSTEM - COMPREHENSIVE AUTOMATED TEST SUITE ");
        System.out.println("  B.Tech Artificial Intelligence and Data Science - Project Verification         ");
        System.out.println("================================================================================\n");

        runTextPreprocessorTests();
        runNaiveBayesClassificationTests();
        runStatusTransitionTests();
        runSecurityAndHashingTests();
        runValidationTests();
        runOopModelTests();
        runMachineLearningEvaluationReport();

        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.printf("TEST SUITE RESULTS: %d PASSED, %d FAILED\n", totalPassed, totalFailed);
        System.out.println("--------------------------------------------------------------------------------");
        if (totalFailed == 0) {
            System.out.println("ALL AUTOMATED TESTS PASSED SUCCESSFULLY! PROJECT READY FOR EVALUATION.");
        } else {
            System.err.println("SOME TESTS FAILED! Review output above.");
            System.exit(1);
        }
    }

    private static void assertTrue(boolean condition, String testName) {
        if (condition) {
            System.out.println("  [PASS] " + testName);
            totalPassed++;
        } else {
            System.err.println("  [FAIL] " + testName);
            totalFailed++;
        }
    }

    private static void assertEquals(Object expected, Object actual, String testName) {
        boolean match = (expected == null && actual == null) || (expected != null && expected.equals(actual));
        if (match) {
            System.out.println("  [PASS] " + testName);
            totalPassed++;
        } else {
            System.err.println("  [FAIL] " + testName + " | Expected: " + expected + ", Got: " + actual);
            totalFailed++;
        }
    }

    private static void runTextPreprocessorTests() {
        System.out.println("=== 1. TEXT PREPROCESSING & NLP TOKENIZATION TESTS ===");
        TextPreprocessor tp = new TextPreprocessor();

        List<String> tokens1 = tp.tokenize("Fan is NOT working in room 304!!!");
        assertTrue(tokens1.contains("fan"), "Tokenize preserves domain keyword 'fan'");
        assertTrue(tokens1.contains("working"), "Tokenize preserves domain keyword 'working'");
        assertTrue(tokens1.contains("room"), "Tokenize preserves domain keyword 'room'");
        assertTrue(!tokens1.contains("is"), "Tokenize filters stopword 'is'");
        assertTrue(!tokens1.contains("in"), "Tokenize filters stopword 'in'");

        List<String> emptyTokens = tp.tokenize("    ");
        assertTrue(emptyTokens.isEmpty(), "Empty string returns empty token list");

        List<String> nullTokens = tp.tokenize(null);
        assertTrue(nullTokens.isEmpty(), "Null input returns empty token list");
    }

    private static void runNaiveBayesClassificationTests() {
        System.out.println("\n=== 2. MULTINOMIAL NAIVE BAYES CLASSIFIER TESTS ===");
        MultinomialNaiveBayesClassifier classifier = MultinomialNaiveBayesClassifier.getInstance();

        // Test 1: Electrical
        ClassificationResult r1 = classifier.predict("Tube light is flickering and switch board has spark");
        assertEquals("Electrical", r1.getCategory(), "Predict Electrical for tube light and switch spark");
        assertTrue(r1.getConfidence() > 0.60, "Electrical prediction confidence > 60%");

        // Test 2: Plumbing
        ClassificationResult r2 = classifier.predict("Water is continuously leaking from bathroom tap washbasin drainage clogged");
        assertEquals("Plumbing", r2.getCategory(), "Predict Plumbing for water leak and drainage clogged");

        // Test 3: Internet
        ClassificationResult r3 = classifier.predict("Hostel wifi connection is disconnected and internet is very slow");
        assertEquals("Internet", r3.getCategory(), "Predict Internet for wifi and slow connection");

        // Test 4: Food
        ClassificationResult r4 = classifier.predict("Mess dinner food was served cold and dal was spoiled");
        assertEquals("Food", r4.getCategory(), "Predict Food for cold dinner and spoiled dal");

        // Test 5: Room Maintenance
        ClassificationResult r5 = classifier.predict("Room door lock is damaged and cupboard hinge is broken");
        assertEquals("Room Maintenance", r5.getCategory(), "Predict Room Maintenance for door lock and cupboard");

        // Test 6: Security
        ClassificationResult r6 = classifier.predict("Corridor security light is broken and stranger entered gate");
        assertEquals("Security", r6.getCategory(), "Predict Security for security light and gate");
    }

    private static void runStatusTransitionTests() {
        System.out.println("\n=== 3. COMPLAINT LIFECYCLE & STATUS TRANSITION TESTS ===");
        assertTrue(ComplaintStatus.SUBMITTED.canTransitionTo(ComplaintStatus.UNDER_REVIEW), "SUBMITTED -> UNDER_REVIEW allowed");
        assertTrue(ComplaintStatus.SUBMITTED.canTransitionTo(ComplaintStatus.ASSIGNED), "SUBMITTED -> ASSIGNED allowed");
        assertTrue(ComplaintStatus.ASSIGNED.canTransitionTo(ComplaintStatus.IN_PROGRESS), "ASSIGNED -> IN_PROGRESS allowed");
        assertTrue(ComplaintStatus.IN_PROGRESS.canTransitionTo(ComplaintStatus.RESOLVED), "IN_PROGRESS -> RESOLVED allowed");
        assertTrue(ComplaintStatus.RESOLVED.canTransitionTo(ComplaintStatus.CLOSED), "RESOLVED -> CLOSED allowed");
        assertTrue(ComplaintStatus.RESOLVED.canTransitionTo(ComplaintStatus.IN_PROGRESS), "RESOLVED -> IN_PROGRESS allowed (Reopening)");
        assertTrue(!ComplaintStatus.CLOSED.canTransitionTo(ComplaintStatus.IN_PROGRESS), "CLOSED is terminal");
    }

    private static void runSecurityAndHashingTests() {
        System.out.println("\n=== 4. SECURITY & CRYPTOGRAPHIC HASHING TESTS ===");
        String pass = "StudentCollege2026!";
        String hash = PasswordUtil.hashPassword(pass);

        assertTrue(hash != null && hash.contains(":"), "Hash format is iterations:salt:hash");
        assertTrue(PasswordUtil.verifyPassword(pass, hash), "Correct password verified successfully");
        assertTrue(!PasswordUtil.verifyPassword("IncorrectPassword", hash), "Wrong password rejected");

        // Salt uniqueness
        String hash2 = PasswordUtil.hashPassword(pass);
        assertTrue(!hash.equals(hash2), "Unique salts produce unique hash outputs");
        assertTrue(PasswordUtil.verifyPassword(pass, hash2), "Second hash verified successfully");
    }

    private static void runValidationTests() {
        System.out.println("\n=== 5. INPUT SANITIZATION & VALIDATION TESTS ===");
        String xss = "<script>alert('hack')</script>";
        String sanitized = ValidationUtil.sanitize(xss);
        assertTrue(!sanitized.contains("<script>"), "HTML tags sanitized against XSS");

        boolean threwEmail = false;
        try {
            ValidationUtil.validateEmail("invalid-email-format");
        } catch (ValidationException e) {
            threwEmail = true;
        }
        assertTrue(threwEmail, "Invalid email format rejected");
    }

    private static void runOopModelTests() {
        System.out.println("\n=== 6. OBJECT-ORIENTED PROGRAMMING INHERITANCE & POLYMORPHISM TESTS ===");
        Student student = new Student();
        student.setName("Aarav Verma");
        student.setEmail("aarav@student.edu");
        student.setStudentId("STU202601");
        student.setRoomNumber("304");
        student.setHostelBlock("Block A");

        assertEquals("STUDENT", student.getRole(), "Student inherits User and sets role");
        assertTrue(student.canSubmitComplaints(), "Student polymorphic method canSubmitComplaints() = true");
        assertTrue(!student.canManageComplaints(), "Student polymorphic method canManageComplaints() = false");
        assertEquals("Hostel Resident / Student", student.getRoleTitle(), "Polymorphic getRoleTitle()");
    }

    private static void runMachineLearningEvaluationReport() {
        System.out.println("\n=== 7. MACHINE LEARNING EMPIRICAL MODEL EVALUATION ===");
        try {
            EvaluationMetrics metrics = ModelEvaluator.evaluateFromClasspath("/ml/training-data.csv", 0.80, 42L);
            assertTrue(metrics.getAccuracy() >= 0.65, "Measured Out-of-Sample Accuracy >= 65% on 8-class problem");
            assertTrue(metrics.getMacroF1Score() >= 0.60, "Macro F1-Score >= 60%");
            System.out.printf("  Measured Model Accuracy: %.2f%%\n", metrics.getAccuracy() * 100);
            System.out.printf("  Measured Macro F1-Score: %.2f%%\n", metrics.getMacroF1Score() * 100);
            System.out.printf("  Total Test Complaints Evaluated: %d\n", metrics.getTotalTestSamples());
        } catch (Exception e) {
            System.err.println("  Failed to run evaluation: " + e.getMessage());
            totalFailed++;
        }
    }
}
