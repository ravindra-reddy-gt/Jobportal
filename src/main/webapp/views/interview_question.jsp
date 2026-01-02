<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Interview Question · NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/css/modern-styles.css'/>">
    <style>
        .question-card {
            border: 2px solid var(--color-primary);
            border-radius: var(--radius);
            padding: 2rem;
            margin-bottom: 2rem;
            background: linear-gradient(135deg, #eff6ff, #dbeafe);
        }
        .question-type {
            display: inline-block;
            padding: 0.5rem 1rem;
            border-radius: 20px;
            font-size: 0.75rem;
            font-weight: 600;
            margin-bottom: 1rem;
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
        .progress-bar-container {
            margin-bottom: 2rem;
        }
        .progress-bar {
            height: 12px;
            border-radius: var(--radius-sm);
            background: #e5e7eb;
            overflow: hidden;
        }
        .progress-fill {
            height: 100%;
            background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
            border-radius: var(--radius-sm);
            transition: width 0.3s;
        }
        textarea {
            min-height: 250px;
            border: 2px solid var(--color-border);
            border-radius: var(--radius-sm);
            padding: 1rem;
            font-family: 'Poppins', sans-serif;
            font-size: 1rem;
            transition: all 0.2s;
        }
        textarea:focus {
            border-color: var(--color-primary);
            box-shadow: 0 0 0 3px rgba(25, 118, 210, 0.1);
            outline: none;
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
        <div style="margin-bottom: 2rem; padding: 1.5rem; background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%); border-radius: var(--radius); color: white;">
            <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem;">
                <div>
                    <h1 style="color: white; margin-bottom: 0.5rem; font-size: 2rem;">🎤 Mock Interview</h1>
                    <p style="color: rgba(255,255,255,0.9); margin: 0;">Answer the question below</p>
                </div>
                <span style="padding: 0.5rem 1rem; background: rgba(255,255,255,0.2); color: white; border-radius: var(--radius-sm); font-size: 0.875rem; font-weight: 500;">
                    Question ${currentQuestionNumber} of ${totalQuestions}
                </span>
            </div>
        </div>

        <c:if test="${not empty session.jobRole}">
            <div class="card-modern" style="border-left: 4px solid var(--color-primary); margin-bottom: 1.5rem; background: #eff6ff;">
                <p style="margin: 0; color: #1e40af; font-weight: 500;">
                    <i class="bi bi-briefcase"></i> <strong>Job Role:</strong> ${session.jobRole}
                </p>
            </div>
        </c:if>

        <!-- Progress Bar -->
        <div class="progress-bar-container">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.5rem;">
                <span style="font-size: 0.875rem; color: #666; font-weight: 500;">Progress</span>
                <span style="font-size: 0.875rem; color: #666; font-weight: 600;">${currentQuestionNumber} / ${totalQuestions}</span>
            </div>
            <div class="progress-bar">
                <div class="progress-fill" style="width: ${(currentQuestionNumber / totalQuestions) * 100}%"></div>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="card-modern" style="border-left: 4px solid var(--color-error); margin-bottom: 1.5rem; background: #fef2f2;">
                <p style="margin: 0; color: #991b1b; font-weight: 500;">${error}</p>
            </div>
        </c:if>

        <!-- Question Card -->
        <div class="question-card">
            <c:choose>
                <c:when test="${question.questionType == 'TECHNICAL'}">
                    <span class="question-type type-technical">TECHNICAL</span>
                </c:when>
                <c:when test="${question.questionType == 'BEHAVIORAL'}">
                    <span class="question-type type-behavioral">BEHAVIORAL</span>
                </c:when>
                <c:when test="${question.questionType == 'SYSTEM_DESIGN'}">
                    <span class="question-type type-system-design">SYSTEM DESIGN</span>
                </c:when>
            </c:choose>
            
            <h2 style="margin: 0; font-size: 1.5rem; line-height: 1.6; color: var(--color-text);">${question.question}</h2>
        </div>

        <!-- Answer Form -->
        <form action="<c:url value='/interview/answer/${session.id}/${question.id}'/>" method="post">
            <div class="card-modern" style="margin-bottom: 1.5rem;">
                <label for="answer" style="display: block; font-weight: 600; color: var(--color-text); margin-bottom: 0.75rem; font-size: 1rem;">
                    <i class="bi bi-pencil"></i> Your Answer
                    <span style="font-weight: 400; color: #666; font-size: 0.875rem;">(Provide a detailed answer)</span>
                </label>
                <textarea class="form-control" id="answer" name="answer" rows="10" 
                          placeholder="Type your answer here..." required></textarea>
                <div style="margin-top: 0.75rem; padding: 0.75rem; background: #fffbeb; border-left: 3px solid var(--color-warning); border-radius: var(--radius-sm);">
                    <small style="color: #92400e; font-weight: 500;">
                        <i class="bi bi-lightbulb"></i>
                        <c:choose>
                            <c:when test="${question.questionType == 'TECHNICAL'}">
                                Tip: Explain the concept clearly, provide examples, and mention best practices.
                            </c:when>
                            <c:when test="${question.questionType == 'BEHAVIORAL'}">
                                Tip: Use the STAR method (Situation, Task, Action, Result).
                            </c:when>
                            <c:when test="${question.questionType == 'SYSTEM_DESIGN'}">
                                Tip: Consider scalability, performance, database design, and system architecture.
                            </c:when>
                        </c:choose>
                    </small>
                </div>
            </div>

            <div style="display: flex; justify-content: space-between; gap: 0.75rem; flex-wrap: wrap;">
                <a href="<c:url value='/interview/start'/>" class="btn-modern btn-outline-modern" style="flex: 1; min-width: 150px; padding: 1rem; justify-content: center;">
                    <i class="bi bi-x-circle"></i> Cancel
                </a>
                <button type="submit" class="btn-modern btn-primary-modern" style="flex: 1; min-width: 200px; padding: 1rem; font-size: 1.125rem; justify-content: center;">
                    <i class="bi bi-check-circle-fill"></i> Submit Answer
                </button>
            </div>
        </form>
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
