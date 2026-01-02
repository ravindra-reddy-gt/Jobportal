<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Coding Interview Coach · NextHire</title>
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
            <h1 style="color: white; margin-bottom: 0.5rem; font-size: 2.5rem;">💻 Coding Interview Coach</h1>
            <p style="color: rgba(255,255,255,0.9); margin: 0;">Practice coding problems with real-time compilation and execution. Get instant feedback on your solutions.</p>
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
                        <p style="margin: 0; font-weight: 600; color: #92400e;">Coding Interview in Progress!</p>
                        <p style="margin: 0.25rem 0 0; color: #92400e;">You have an ongoing coding interview session.</p>
                    </div>
                    <a href="<c:url value='/interview/question/${inProgressSession.id}'/>" class="btn-modern btn-primary-modern" style="padding: 0.75rem 1.5rem;">
                        <i class="bi bi-play-circle"></i> Continue Interview
                    </a>
                </div>
            </div>
        </c:if>

        <!-- Features Card -->
        <div class="card-modern" style="margin-bottom: 1.5rem;">
            <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 1.5rem;">
                <div class="card-icon" style="background: linear-gradient(135deg, #10b981, #059669);">
                    <i class="bi bi-list-check" style="color: white;"></i>
                </div>
                <h2 style="margin: 0;">Features</h2>
            </div>
            <ul style="list-style: none; padding: 0; display: grid; gap: 0.75rem;">
                <li style="display: flex; align-items: center; gap: 0.75rem; color: #666;">
                    <i class="bi bi-check-circle-fill" style="color: var(--color-success);"></i>
                    <span>Real-time Java code compilation</span>
                </li>
                <li style="display: flex; align-items: center; gap: 0.75rem; color: #666;">
                    <i class="bi bi-check-circle-fill" style="color: var(--color-success);"></i>
                    <span>Automatic test case execution</span>
                </li>
                <li style="display: flex; align-items: center; gap: 0.75rem; color: #666;">
                    <i class="bi bi-check-circle-fill" style="color: var(--color-success);"></i>
                    <span>Instant feedback on your solutions</span>
                </li>
                <li style="display: flex; align-items: center; gap: 0.75rem; color: #666;">
                    <i class="bi bi-check-circle-fill" style="color: var(--color-success);"></i>
                    <span>Score tracking and performance analysis</span>
                </li>
                <li style="display: flex; align-items: center; gap: 0.75rem; color: #666;">
                    <i class="bi bi-check-circle-fill" style="color: var(--color-success);"></i>
                    <span>Multiple coding problems to practice</span>
                </li>
            </ul>
        </div>

        <!-- Start Coding Interview Card -->
        <div class="card-modern">
            <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 1.5rem;">
                <div class="card-icon" style="background: linear-gradient(135deg, #f59e0b, #d97706);">
                    <i class="bi bi-code-square" style="color: white;"></i>
                </div>
                <h2 style="margin: 0;">Start Coding Interview</h2>
            </div>
            <form action="<c:url value='/interview/coding/start'/>" method="post">
                <div style="margin-bottom: 1.5rem;">
                    <label class="form-label" style="display: block; font-weight: 600; color: var(--color-text); margin-bottom: 0.5rem; font-size: 0.875rem;">
                        <i class="bi bi-list-ol"></i> Number of Coding Questions
                    </label>
                    <select class="form-select" id="numberOfQuestions" name="numberOfQuestions" style="width: 100%; padding: 0.75rem 1rem; border: 2px solid var(--color-border); border-radius: var(--radius-sm); font-family: 'Poppins', sans-serif; font-size: 1rem;">
                        <option value="3">3 Questions (Quick Practice)</option>
                        <option value="5" selected>5 Questions (Recommended)</option>
                        <option value="7">7 Questions (Extended Practice)</option>
                        <option value="10">10 Questions (Full Practice)</option>
                    </select>
                    <div style="font-size: 0.75rem; color: #666; margin-top: 0.5rem;">
                        <i class="bi bi-info-circle"></i> Select how many coding problems you want to solve.
                    </div>
                </div>

                <div class="card-modern" style="background: #eff6ff; border-left: 4px solid var(--color-primary); margin-bottom: 1.5rem; padding: 1rem;">
                    <p style="margin: 0; color: #1e40af; font-size: 0.875rem;">
                        <i class="bi bi-info-circle"></i> <strong>Note:</strong> All questions are Java-based. You'll write code, compile it, and run it against test cases. Your solutions will be automatically evaluated.
                    </p>
                </div>

                <button type="submit" class="btn-modern btn-primary-modern" style="width: 100%; padding: 1rem; font-size: 1.125rem; justify-content: center;">
                    <i class="bi bi-play-circle-fill"></i> Start Coding Interview
                </button>
            </form>
        </div>

        <div style="text-align: center; margin-top: 2rem;">
            <a href="<c:url value='/interview/start'/>" class="btn-modern btn-outline-modern" style="padding: 0.75rem 1.5rem;">
                <i class="bi bi-arrow-left"></i> Back to General Interview Coach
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
