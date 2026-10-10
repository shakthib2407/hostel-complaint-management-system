<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.hostel.complaint.ml.EvaluationMetrics" %>
<%@ page import="com.hostel.complaint.ml.MultinomialNaiveBayesClassifier" %>
<%@ page import="java.util.List" %>
<%
    EvaluationMetrics metrics = (EvaluationMetrics) request.getAttribute("metrics");
    MultinomialNaiveBayesClassifier classifier = (MultinomialNaiveBayesClassifier) request.getAttribute("classifier");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Naive Bayes Machine Learning Evaluation | Smart Hostel</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
    <style>
        .cm-table {
            border-collapse: collapse;
            width: 100%;
            font-size: 13px;
            text-align: center;
        }
        .cm-table th, .cm-table td {
            border: 1px solid #e2e8f0;
            padding: 8px 10px;
        }
        .cm-table th {
            background: #f8fafc;
            color: #334155;
            font-weight: 700;
        }
        .cm-diagonal {
            background: #dcfce7 !important;
            font-weight: 700;
            color: #166534;
        }
    </style>
</head>
<body>

<div class="app-container">
    <!-- Admin Sidebar -->
    <aside class="sidebar">
        <div class="sidebar-header">
            <div class="sidebar-brand-icon" style="background: linear-gradient(135deg, #1e40af, #7c3aed);">AD</div>
            <div class="sidebar-brand-text">
                <h2>Smart Hostel</h2>
                <p>Admin Operations</p>
            </div>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section-title">Management</div>
            <a href="<%= request.getContextPath() %>/admin/dashboard" class="nav-link">
                <span>Dashboard Overview</span>
            </a>
            <a href="<%= request.getContextPath() %>/admin/manage-complaints" class="nav-link">
                <span>Manage Complaints</span>
            </a>
            <a href="<%= request.getContextPath() %>/admin/reports" class="nav-link">
                <span>Analytics & Reports</span>
            </a>
            <a href="<%= request.getContextPath() %>/admin/ml-evaluation" class="nav-link active">
                <span>ML Model Evaluation</span>
            </a>

            <div class="nav-section-title" style="margin-top: 20px;">Account</div>
            <a href="<%= request.getContextPath() %>/logout" class="nav-link">
                <span>Sign Out</span>
            </a>
        </nav>
    </aside>

    <main class="main-content">
        <header class="top-bar">
            <div class="page-title">
                <h1>Multinomial Naive Bayes Model Evaluation</h1>
            </div>
            <div class="top-bar-actions">
                <span class="badge badge-ai" style="font-size: 13px;">
                    Algorithm: Multinomial Naive Bayes (Laplace &alpha; = 1.0)
                </span>
            </div>
        </header>

        <div class="content-body">
            <!-- Algorithm Summary Banner -->
            <div class="card" style="background: #f8fafc; border-left: 4px solid #7c3aed;">
                <h3 style="font-size: 16px; font-weight: 700; color: #4c1d95; margin-bottom: 6px;">
                    Empirical Model Evaluation (B.Tech AI &amp; Data Science Standard)
                </h3>
                <p style="font-size: 13px; color: #475569; line-height: 1.6;">
                    The model was evaluated using a rigorous <strong>80% Train / 20% Test stratified split</strong> on the labeled hostel complaint dataset.
                    Text preprocessing includes tokenization, lowercase normalization, punctuation removal, and stopword filtering.
                    Class probabilities are computed with Laplace smoothing and log-space posterior summation.
                </p>
            </div>

            <!-- Statistical KPI Metrics -->
            <div class="stats-grid">
                <div class="stat-card blue">
                    <div class="stat-icon blue">&#127919;</div>
                    <div class="stat-info">
                        <div class="stat-value">
                            <%= metrics != null ? String.format("%.2f%%", metrics.getAccuracy() * 100) : "N/A" %>
                        </div>
                        <div class="stat-label">Model Accuracy</div>
                    </div>
                </div>

                <div class="stat-card emerald">
                    <div class="stat-icon emerald">&#128269;</div>
                    <div class="stat-info">
                        <div class="stat-value">
                            <%= metrics != null ? String.format("%.2f%%", metrics.getMacroPrecision() * 100) : "N/A" %>
                        </div>
                        <div class="stat-label">Macro Precision</div>
                    </div>
                </div>

                <div class="stat-card amber">
                    <div class="stat-icon amber">&#128227;</div>
                    <div class="stat-info">
                        <div class="stat-value">
                            <%= metrics != null ? String.format("%.2f%%", metrics.getMacroRecall() * 100) : "N/A" %>
                        </div>
                        <div class="stat-label">Macro Recall</div>
                    </div>
                </div>

                <div class="stat-card purple">
                    <div class="stat-icon purple">&#9878;</div>
                    <div class="stat-info">
                        <div class="stat-value">
                            <%= metrics != null ? String.format("%.2f%%", metrics.getMacroF1Score() * 100) : "N/A" %>
                        </div>
                        <div class="stat-label">Macro F1-Score</div>
                    </div>
                </div>
            </div>

            <!-- Per-Class Performance Table -->
            <div class="card">
                <div class="card-header">
                    <div class="card-title">Per-Category Classification Metrics</div>
                    <span style="font-size: 13px; color: #64748b;">
                        Evaluated on <%= metrics != null ? metrics.getTotalTestSamples() : 0 %> test complaints
                    </span>
                </div>

                <div class="table-container">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Category</th>
                                <th>Precision</th>
                                <th>Recall</th>
                                <th>F1-Score</th>
                                <th>Test Support</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (metrics != null) {
                                List<String> cats = metrics.getCategoryList();
                                for (String cat : cats) {
                                    double p = metrics.getPrecisionMap().getOrDefault(cat, 0.0);
                                    double r = metrics.getRecallMap().getOrDefault(cat, 0.0);
                                    double f = metrics.getF1Map().getOrDefault(cat, 0.0);
                                    int sup = metrics.getSupportMap().getOrDefault(cat, 0);
                            %>
                                <tr>
                                    <td><strong><%= cat %></strong></td>
                                    <td><%= String.format("%.2f%%", p * 100) %></td>
                                    <td><%= String.format("%.2f%%", r * 100) %></td>
                                    <td><strong><%= String.format("%.2f%%", f * 100) %></strong></td>
                                    <td><%= sup %> samples</td>
                                </tr>
                            <%  }
                            } %>
                        </tbody>
                        <tfoot>
                            <tr style="background: #f8fafc; font-weight: 700;">
                                <td>Macro Average</td>
                                <td><%= metrics != null ? String.format("%.2f%%", metrics.getMacroPrecision() * 100) : "-" %></td>
                                <td><%= metrics != null ? String.format("%.2f%%", metrics.getMacroRecall() * 100) : "-" %></td>
                                <td><%= metrics != null ? String.format("%.2f%%", metrics.getMacroF1Score() * 100) : "-" %></td>
                                <td><%= metrics != null ? metrics.getTotalTestSamples() : 0 %> samples</td>
                            </tr>
                        </tfoot>
                    </table>
                </div>
            </div>

            <!-- Confusion Matrix Table -->
            <div class="card">
                <div class="card-header">
                    <div class="card-title">Confusion Matrix (Actual Rows vs. Predicted Columns)</div>
                    <span style="font-size: 12px; color: #166534; font-weight: 600;">
                        Green cells highlight true positive matches
                    </span>
                </div>

                <div class="table-container">
                    <table class="cm-table">
                        <thead>
                            <tr>
                                <th style="text-align: left;">Actual \ Predicted</th>
                                <% if (metrics != null) {
                                    for (String col : metrics.getCategoryList()) { %>
                                        <th><%= col %></th>
                                <%  }
                                } %>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (metrics != null) {
                                List<String> cats = metrics.getCategoryList();
                                int[][] cm = metrics.getConfusionMatrix();
                                for (int i = 0; i < cats.size(); i++) { %>
                                    <tr>
                                        <th style="text-align: left;"><%= cats.get(i) %></th>
                                        <% for (int j = 0; j < cats.size(); j++) { 
                                            boolean isDiag = (i == j);
                                        %>
                                            <td class="<%= isDiag ? "cm-diagonal" : "" %>">
                                                <%= cm[i][j] %>
                                            </td>
                                        <% } %>
                                    </tr>
                            <%  }
                            } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<script src="<%= request.getContextPath() %>/assets/js/main.js"></script>
</body>
</html>
