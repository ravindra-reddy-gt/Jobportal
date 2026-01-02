<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Interview History · NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/css/modern-styles.css'/>">
    <style>
        .session-card {
            transition: transform 0.2s, box-shadow 0.2s;
        }
        .session-card:hover {
            transform: translateY(-4px);
            box-shadow: var(--shadow-md);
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
        .status-badge {
            padding: 0.375rem 0.75rem;
            border-radius: 20px;
            font-size: 0.75rem;
            font-weight: 600;
            display: inline-block;
        }
        .status-completed {
            background-color: var(--color-success);
            color: white;
        }
        .status-in-progress {
            background-color: var(--color-warning);
            color: #333;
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
        <div style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem;">
            <div>
                <h1 style="margin: 0; margin-bottom: 0.5rem; font-size: 2.5rem;">📊 Interview History</h1>
                <p style="color: #666; margin: 0;">View your past interview sessions and track your progress</p>
            </div>
            <a href="<c:url value='/interview/start'/>" class="btn-modern btn-primary-modern" style="padding: 0.75rem 1.5rem;">
                <i class="bi bi-plus-circle"></i> Start New Interview
            </a>
        </div>

        <c:if test="${empty sessions}">
            <div class="card-modern" style="text-align: center; padding: 4rem;">
                <i class="bi bi-inbox" style="font-size: 4rem; color: #d1d5db; margin-bottom: 1rem; display: block;"></i>
                <h3 style="margin-bottom: 0.75rem;">No Interview Sessions Yet</h3>
                <p style="color: #666; margin-bottom: 2rem;">Start your first mock interview to practice and improve your interview skills!</p>
                <a href="<c:url value='/interview/start'/>" class="btn-modern btn-primary-modern">
                    <i class="bi bi-play-circle-fill"></i> Start Interview
                </a>
            </div>
        </c:if>

        <div class="grid-modern" th:if="${!empty sessions}">
            <c:forEach var="session" items="${sessions}">
                <div class="card-modern session-card">
                    <div style="display: flex; align-items: start; gap: 1rem; margin-bottom: 1rem;">
                        <div class="card-icon" style="background: linear-gradient(135deg, var(--color-primary), #2563eb);">
                            <i class="bi bi-chat-left-text" style="color: white;"></i>
                        </div>
                        <div style="flex: 1;">
                            <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 0.75rem; flex-wrap: wrap; gap: 0.5rem;">
                                <div>
                                    <h3 style="margin: 0; margin-bottom: 0.25rem; font-size: 1.25rem;">
                                        <c:choose>
                                            <c:when test="${not empty session.jobRole}">
                                                ${session.jobRole}
                                            </c:when>
                                            <c:otherwise>
                                                General Interview
                                            </c:otherwise>
                                        </c:choose>
                                    </h3>
                                    <p style="margin: 0; color: #666; font-size: 0.875rem;">
                                        <c:if test="${not empty session.category}">
                                            Category: ${session.category} | 
                                        </c:if>
                                        Questions: ${session.answeredQuestions}/${session.totalQuestions}
                                    </p>
                                </div>
                                <div style="text-align: right;">
                                    <c:choose>
                                        <c:when test="${session.status == 'COMPLETED'}">
                                            <span class="status-badge status-completed">COMPLETED</span>
                                        </c:when>
                                        <c:when test="${session.status == 'IN_PROGRESS'}">
                                            <span class="status-badge status-in-progress">IN PROGRESS</span>
                                        </c:when>
                                    </c:choose>
                                    <c:if test="${not empty session.averageScore}">
                                        <div style="margin-top: 0.5rem;">
                                            <c:choose>
                                                <c:when test="${session.averageScore >= 80}">
                                                    <span class="score-badge score-excellent"><fmt:formatNumber value="${session.averageScore}" maxFractionDigits="1"/>%</span>
                                                </c:when>
                                                <c:when test="${session.averageScore >= 60}">
                                                    <span class="score-badge score-good"><fmt:formatNumber value="${session.averageScore}" maxFractionDigits="1"/>%</span>
                                                </c:when>
                                                <c:when test="${session.averageScore >= 40}">
                                                    <span class="score-badge score-average"><fmt:formatNumber value="${session.averageScore}" maxFractionDigits="1"/>%</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="score-badge score-poor"><fmt:formatNumber value="${session.averageScore}" maxFractionDigits="1"/>%</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:if>
                                </div>
                            </div>
                            <div style="padding: 0.75rem; background: #f9fafb; border-radius: var(--radius-sm); margin-bottom: 0.75rem;">
                                <div style="font-size: 0.75rem; color: #666; margin-bottom: 0.25rem;">Started</div>
                                <div style="font-size: 0.875rem; color: var(--color-text); font-weight: 500;">
                                    <c:choose>
                                        <c:when test="${not empty session.startedAt}">
                                            <%
                                                com.sarthakab.jobportal.model.InterviewSession sess = (com.sarthakab.jobportal.model.InterviewSession) pageContext.findAttribute("session");
                                                if (sess != null && sess.getStartedAt() != null) {
                                                    out.print(sess.getStartedAt().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
                                                } else {
                                                    out.print("N/A");
                                                }
                                            %>
                                        </c:when>
                                        <c:otherwise>N/A</c:otherwise>
                                    </c:choose>
                                </div>
                                <c:if test="${not empty session.completedAt}">
                                    <div style="font-size: 0.75rem; color: #666; margin-top: 0.5rem; margin-bottom: 0.25rem;">Completed</div>
                                    <div style="font-size: 0.875rem; color: var(--color-text); font-weight: 500;">
                                        <%
                                            com.sarthakab.jobportal.model.InterviewSession sess2 = (com.sarthakab.jobportal.model.InterviewSession) pageContext.findAttribute("session");
                                            if (sess2 != null && sess2.getCompletedAt() != null) {
                                                out.print(sess2.getCompletedAt().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
                                            }
                                        %>
                                    </div>
                                </c:if>
                            </div>
                            <c:if test="${not empty session.overallFeedback}">
                                <div style="margin-bottom: 0.75rem;">
                                    <div style="font-size: 0.75rem; color: #666; margin-bottom: 0.25rem; font-weight: 600;">Overall Feedback</div>
                                    <p style="color: #666; font-size: 0.875rem; white-space: pre-line; max-height: 100px; overflow: hidden; margin: 0; line-height: 1.5;">
                                        ${session.overallFeedback}
                                    </p>
                                </div>
                            </c:if>
                        </div>
                    </div>

                    <div style="display: flex; gap: 0.5rem; padding-top: 1rem; border-top: 1px solid var(--color-border);">
                        <c:choose>
                            <c:when test="${session.status == 'IN_PROGRESS'}">
                                <a href="<c:url value='/interview/question/${session.id}'/>" class="btn-modern btn-primary-modern" style="flex: 1; justify-content: center; padding: 0.75rem;">
                                    <i class="bi bi-play-circle"></i> Continue Interview
                                </a>
                            </c:when>
                            <c:when test="${session.status == 'COMPLETED'}">
                                <a href="<c:url value='/interview/feedback/${session.id}'/>" class="btn-modern btn-primary-modern" style="flex: 1; justify-content: center; padding: 0.75rem;">
                                    <i class="bi bi-eye"></i> View Feedback
                                </a>
                            </c:when>
                        </c:choose>
                    </div>
                </div>
            </c:forEach>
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
