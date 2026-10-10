package com.hostel.complaint.controller;

import com.hostel.complaint.ml.EvaluationMetrics;
import com.hostel.complaint.ml.ModelEvaluator;
import com.hostel.complaint.ml.MultinomialNaiveBayesClassifier;
import com.hostel.complaint.model.Administrator;
import com.hostel.complaint.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Controller displaying Machine Learning Naive Bayes performance metrics,
 * accuracy, precision, recall, F1-scores, and confusion matrix.
 */
@WebServlet(name = "MLEvaluationServlet", urlPatterns = {"/admin/ml-evaluation"})
public class MLEvaluationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        if (!(user instanceof Administrator)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            // Run empirical evaluation with 80/20 train/test split
            EvaluationMetrics metrics = ModelEvaluator.evaluateFromClasspath("/ml/training-data.csv", 0.80, 42L);
            MultinomialNaiveBayesClassifier classifier = MultinomialNaiveBayesClassifier.getInstance();

            request.setAttribute("metrics", metrics);
            request.setAttribute("classifier", classifier);
            request.getRequestDispatcher("/admin/ml-evaluation.jsp").forward(request, response);

        } catch (Exception e) {
            request.setAttribute("errorMessage", "Error running ML model evaluation: " + e.getMessage());
            request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
        }
    }
}
