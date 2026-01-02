<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Start Mock Interview · NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/css/modern-styles.css'/>">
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
            <h1 style="color: white; margin-bottom: 0.5rem; font-size: 2.5rem;">
                🎤 AI Interview Coach
            </h1>
            <p style="color: rgba(255,255,255,0.9); margin: 0;">Practice with job-specific interview questions and get instant feedback</p>
        </div>

        <!-- Flash Messages -->
        <c:if test="${not empty success}">
            <div class="card-modern" style="border-left: 4px solid var(--color-success); margin-bottom: 1.5rem; background: #f0fdf4;">
                <p style="margin: 0; color: #065f46; font-weight: 500;">${success}</p>
            </div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="card-modern" style="border-left: 4px solid var(--color-error); margin-bottom: 1.5rem; background: #fef2f2;">
                <p style="margin: 0; color: #991b1b; font-weight: 500;">${error}</p>
            </div>
        </c:if>
        <c:if test="${not empty message}">
            <div class="card-modern" style="border-left: 4px solid var(--color-primary); margin-bottom: 1.5rem; background: #eff6ff;">
                <p style="margin: 0; color: #1e40af; font-weight: 500;">${message}</p>
            </div>
        </c:if>

        <c:if test="${not empty inProgressSession}">
            <div class="card-modern" style="border-left: 4px solid var(--color-warning); margin-bottom: 1.5rem; background: #fffbeb;">
                <div style="display: flex; align-items: center; gap: 1rem; flex-wrap: wrap;">
                    <i class="bi bi-exclamation-triangle-fill" style="font-size: 2rem; color: var(--color-warning);"></i>
                    <div style="flex: 1;">
                        <p style="margin: 0; font-weight: 600; color: #92400e;">Interview in Progress!</p>
                        <p style="margin: 0.25rem 0 0; color: #92400e;">You have an ongoing interview session.</p>
                    </div>
                    <a href="<c:url value='/interview/question/${inProgressSession.id}'/>" class="btn-modern btn-primary-modern" style="padding: 0.75rem 1.5rem;">
                        <i class="bi bi-play-circle"></i> Continue Interview
                    </a>
                </div>
            </div>
        </c:if>

        <!-- Start New Interview Card -->
        <div class="card-modern" style="margin-bottom: 1.5rem;">
            <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 1.5rem;">
                <div class="card-icon" style="background: linear-gradient(135deg, #f59e0b, #d97706);">
                    <i class="bi bi-mic" style="color: white;"></i>
                </div>
                <h2 style="margin: 0;">Start New Interview</h2>
            </div>
            <form action="<c:url value='/interview/start'/>" method="post">
                <div style="margin-bottom: 1.5rem;">
                    <label class="form-label" style="display: block; font-weight: 600; color: var(--color-text); margin-bottom: 0.5rem; font-size: 0.875rem;">
                        <i class="bi bi-briefcase"></i> Select a Job (Optional)
                    </label>
                    <select class="form-select" id="jobId" name="jobId" style="width: 100%; padding: 0.75rem 1rem; border: 2px solid var(--color-border); border-radius: var(--radius-sm); font-family: 'Poppins', sans-serif; font-size: 1rem;">
                        <option value="">-- Select a Job --</option>
                        <c:forEach var="job" items="${jobs}">
                            <option value="${job.postId}">${job.postProfile} - ${job.location}</option>
                        </c:forEach>
                    </select>
                    <div style="font-size: 0.75rem; color: #666; margin-top: 0.5rem;">
                        <i class="bi bi-info-circle"></i> Selecting a job will generate job-specific questions.
                    </div>
                </div>

                <div style="margin-bottom: 1.5rem;">
                    <label class="form-label" style="display: block; font-weight: 600; color: var(--color-text); margin-bottom: 0.5rem; font-size: 0.875rem;">
                        <i class="bi bi-person-badge"></i> Or Enter Job Role
                    </label>
                    <input type="text" class="form-control" id="jobRole" name="jobRole" placeholder="e.g., Java Developer, Frontend Developer" style="width: 100%; padding: 0.75rem 1rem; border: 2px solid var(--color-border); border-radius: var(--radius-sm); font-family: 'Poppins', sans-serif; font-size: 1rem;">
                    <div style="font-size: 0.75rem; color: #666; margin-top: 0.5rem;">
                        <i class="bi bi-info-circle"></i> Enter a job role if you don't want to select a specific job.
                    </div>
                </div>

                <div style="margin-bottom: 1.5rem;">
                    <label class="form-label" style="display: block; font-weight: 600; color: var(--color-text); margin-bottom: 0.5rem; font-size: 0.875rem;">
                        <i class="bi bi-tags"></i> Category (Optional)
                    </label>
                    <select class="form-select" id="category" name="category" style="width: 100%; padding: 0.75rem 1rem; border: 2px solid var(--color-border); border-radius: var(--radius-sm); font-family: 'Poppins', sans-serif; font-size: 1rem;">
                        <option value="">-- Auto-detect from job --</option>
                        <option value="Java">Java/Spring Boot</option>
                        <option value="Frontend">Frontend/JavaScript</option>
                        <option value="Database">Database/SQL</option>
                        <option value="General">General</option>
                    </select>
                    <div style="font-size: 0.75rem; color: #666; margin-top: 0.5rem;">
                        <i class="bi bi-info-circle"></i> Select a category to customize question types.
                    </div>
                </div>

                <button type="submit" class="btn-modern btn-primary-modern" style="width: 100%; padding: 1rem; font-size: 1.125rem; justify-content: center;">
                    <i class="bi bi-play-circle-fill"></i> Start Interview
                </button>
            </form>
        </div>

        <!-- Interview History Card -->
        <div class="card-modern" style="margin-bottom: 1.5rem;">
            <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 1rem;">
                <div class="card-icon" style="background: linear-gradient(135deg, #3b82f6, #2563eb);">
                    <i class="bi bi-clock-history" style="color: white;"></i>
                </div>
                <h2 style="margin: 0;">📊 Interview History</h2>
            </div>
            <p style="color: #666; margin-bottom: 1.5rem;">View your past interview sessions and track your progress.</p>
            <a href="<c:url value='/interview/history'/>" class="btn-modern btn-outline-modern" style="width: 100%; justify-content: center;">
                <i class="bi bi-clock-history"></i> View History
            </a>
        </div>

        <!-- Tips Card -->
        <div class="card-modern">
            <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 1rem;">
                <div class="card-icon" style="background: linear-gradient(135deg, #10b981, #059669);">
                    <i class="bi bi-lightbulb" style="color: white;"></i>
                </div>
                <h2 style="margin: 0;">💡 Tips for Success</h2>
            </div>
            <ul style="line-height: 2; padding-left: 1.5rem; color: #666;">
                <li>Answer questions in detail with examples</li>
                <li>Use the STAR method for behavioral questions</li>
                <li>Explain your thought process for technical questions</li>
                <li>Review feedback after each session</li>
            </ul>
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
