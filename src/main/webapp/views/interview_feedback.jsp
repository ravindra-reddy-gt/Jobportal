<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Interview Feedback · NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/css/modern-styles.css'/>">
    <style>
        .score-card {
            background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%);
            color: white;
            border-radius: var(--radius);
            padding: 3rem;
            margin-bottom: 2rem;
            text-align: center;
        }
        .score-value {
            font-size: 5rem;
            font-weight: 700;
            margin: 1rem 0;
        }
        .question-feedback {
            border: 2px solid var(--color-border);
            border-radius: var(--radius);
            padding: 1.5rem;
            margin-bottom: 1.5rem;
            background: white;
            transition: all 0.2s;
        }
        .question-feedback:hover {
            box-shadow: var(--shadow-md);
        }
        .question-type {
            display: inline-block;
            padding: 0.5rem 1rem;
            border-radius: 20px;
            font-size: 0.75rem;
            font-weight: 600;
            margin-bottom: 0.75rem;
        }
        .type-technical {
            background-color: var(--color-primary);
            color: white;
        }
        .type-behavioral {
            background-color: var(--color-success);
            color: white;
        }
        .type-system-design {
            background-color: var(--color-warning);
            color: #333;
        }
        .score-badge {
            font-size: 1rem;
            font-weight: 600;
            padding: 0.5rem 1rem;
            border-radius: 20px;
            display: inline-block;
        }
        .score-excellent {
            background-color: var(--color-success);
            color: white;
        }
        .score-good {
            background-color: #3b82f6;
            color: white;
        }
        .score-average {
            background-color: var(--color-warning);
            color: #333;
        }
        .score-poor {
            background-color: var(--color-error);
            color: white;
        }
        .overall-feedback {
            background: linear-gradient(135deg, #eff6ff, #dbeafe);
            border-left: 4px solid var(--color-primary);
            padding: 1.5rem;
            border-radius: var(--radius);
            margin-bottom: 2rem;
        }
    </style>
</head>
<body>
    <!-- Modern Navbar -->
    <nav class="navbar-modern">
        <div class="container-modern" style="max-width: 1400px; padding: 0 2rem;">
            <div style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
                <a class="navbar-brand" href="<c:url value='/home'/>">
                    <i class="bi bi-briefcase-fill"></i> NextHire
                </a>
                <ul class="navbar-nav" style="flex-direction: row;">
                    <li><a class="nav-link" href="<c:url value='/dashboard/user'/>">Dashboard</a></li>
                    <li style="display: flex; align-items: center; gap: 1rem;">
                        <form action="<c:url value='/logout'/>" method="post" style="margin: 0;">
                            <button class="btn-modern btn-outline-modern" type="submit" style="padding: 0.5rem 1rem;">Logout</button>
                        </form>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <div class="container-modern fade-in">
        <!-- Header -->
        <div style="margin-bottom: 2rem; padding: 2rem; background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%); border-radius: var(--radius); color: white;">
            <h1 style="color: white; margin-bottom: 0.5rem; font-size: 2.5rem;">📊 Interview Feedback</h1>
            <p style="color: rgba(255,255,255,0.9); margin: 0;">Review your performance and detailed feedback</p>
        </div>

        <c:if test="${not empty session.jobRole}">
            <div class="card-modern" style="border-left: 4px solid var(--color-primary); margin-bottom: 1.5rem; background: #eff6ff;">
                <p style="margin: 0; color: #1e40af; font-weight: 500;">
                    <i class="bi bi-briefcase"></i> <strong>Job Role:</strong> ${session.jobRole}
                </p>
            </div>
        </c:if>

        <!-- Overall Score Card -->
        <div class="score-card">
            <h2 style="color: white; margin-bottom: 1rem; font-size: 1.5rem;">Overall Score</h2>
            <div class="score-value">
                <fmt:formatNumber value="${session.averageScore}" maxFractionDigits="1"/>
            </div>
            <c:choose>
                <c:when test="${session.averageScore >= 80}">
                    <span class="score-badge score-excellent">Excellent!</span>
                </c:when>
                <c:when test="${session.averageScore >= 60}">
                    <span class="score-badge score-good">Good</span>
                </c:when>
                <c:when test="${session.averageScore >= 40}">
                    <span class="score-badge score-average">Average</span>
                </c:when>
                <c:otherwise>
                    <span class="score-badge score-poor">Needs Improvement</span>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Overall Feedback -->
        <c:if test="${not empty session.overallFeedback}">
            <div class="overall-feedback">
                <div style="display: flex; align-items: center; gap: 0.75rem; margin-bottom: 1rem;">
                    <div class="card-icon" style="background: linear-gradient(135deg, var(--color-primary), #2563eb);">
                        <i class="bi bi-chat-dots" style="color: white;"></i>
                    </div>
                    <h3 style="margin: 0;">Overall Feedback</h3>
                </div>
                <p style="white-space: pre-line; color: var(--color-text); line-height: 1.6; margin: 0;">${session.overallFeedback}</p>
            </div>
        </c:if>

        <!-- Question-by-Question Feedback -->
        <h2 style="margin-bottom: 1.5rem; margin-top: 2rem;">Question-by-Question Feedback</h2>
        <c:forEach var="q" items="${questions}" varStatus="status">
            <div class="question-feedback">
                <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 1rem; flex-wrap: wrap; gap: 0.5rem;">
                    <div>
                        <c:choose>
                            <c:when test="${q.questionType == 'TECHNICAL'}">
                                <span class="question-type type-technical">TECHNICAL</span>
                            </c:when>
                            <c:when test="${q.questionType == 'BEHAVIORAL'}">
                                <span class="question-type type-behavioral">BEHAVIORAL</span>
                            </c:when>
                            <c:when test="${q.questionType == 'SYSTEM_DESIGN'}">
                                <span class="question-type type-system-design">SYSTEM DESIGN</span>
                            </c:when>
                        </c:choose>
                        <c:choose>
                            <c:when test="${q.score >= 80}">
                                <span class="score-badge score-excellent" style="margin-left: 0.5rem;"><fmt:formatNumber value="${q.score}" maxFractionDigits="1"/>%</span>
                            </c:when>
                            <c:when test="${q.score >= 60}">
                                <span class="score-badge score-good" style="margin-left: 0.5rem;"><fmt:formatNumber value="${q.score}" maxFractionDigits="1"/>%</span>
                            </c:when>
                            <c:when test="${q.score >= 40}">
                                <span class="score-badge score-average" style="margin-left: 0.5rem;"><fmt:formatNumber value="${q.score}" maxFractionDigits="1"/>%</span>
                            </c:when>
                            <c:otherwise>
                                <span class="score-badge score-poor" style="margin-left: 0.5rem;"><fmt:formatNumber value="${q.score}" maxFractionDigits="1"/>%</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <h3 style="margin-bottom: 1rem; font-size: 1.25rem; color: var(--color-text);">Question ${q.questionNumber}: ${q.question}</h3>
                
                <div style="margin-bottom: 1rem;">
                    <strong style="color: var(--color-text); display: block; margin-bottom: 0.5rem;">Your Answer:</strong>
                    <div style="padding: 1rem; background: #f9fafb; border-radius: var(--radius-sm); border: 1px solid var(--color-border);">
                        <p style="white-space: pre-line; color: #666; margin: 0; line-height: 1.6;">${q.userAnswer}</p>
                    </div>
                </div>

                <c:if test="${not empty q.feedback}">
                    <div>
                        <strong style="color: var(--color-text); display: block; margin-bottom: 0.5rem;">Feedback:</strong>
                        <div style="padding: 1rem; background: #fffbeb; border-left: 3px solid var(--color-warning); border-radius: var(--radius-sm);">
                            <p style="white-space: pre-line; color: #92400e; margin: 0; line-height: 1.6;">${q.feedback}</p>
                        </div>
                    </div>
                </c:if>
            </div>
        </c:forEach>

        <!-- Action Buttons -->
        <div style="display: flex; justify-content: space-between; gap: 0.75rem; margin-top: 2rem; flex-wrap: wrap;">
            <a href="<c:url value='/interview/start'/>" class="btn-modern btn-outline-modern" style="flex: 1; min-width: 200px; padding: 1rem; justify-content: center;">
                <i class="bi bi-plus-circle"></i> Start New Interview
            </a>
            <a href="<c:url value='/interview/history'/>" class="btn-modern btn-primary-modern" style="flex: 1; min-width: 200px; padding: 1rem; justify-content: center;">
                <i class="bi bi-clock-history"></i> View Interview History
            </a>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        window.addEventListener('scroll', function() {
            const navbar = document.querySelector('.navbar-modern');
            if (window.scrollY > 50) {
                navbar.classList.add('scrolled');
            } else {
                navbar.classList.remove('scrolled');
            }
        });
    </script>
</body>
</html>
