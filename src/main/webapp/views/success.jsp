<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.sarthakab.jobportal.model.JobPost" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@page isELIgnored="false" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Job Post Details · NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/modern-styles.css'/>">
</head>
<body>
    <!-- Modern Navbar -->
    <nav class="navbar-modern">
        <div class="container-modern" style="max-width: 1400px; padding: 0 2rem;">
            <div style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
                <a class="navbar-brand" href="home">
                    <i class="bi bi-briefcase-fill"></i> NextHire
                </a>
                <ul class="navbar-nav" style="flex-direction: row;">
                    <li><a class="nav-link" href="home">Home</a></li>
                    <li><a class="nav-link" href="viewalljobs">All Jobs</a></li>
                    <li><a class="nav-link" href="https://sarthakboraste2652.github.io/Sarthaks-Portfolio/" target="_blank">Contact</a></li>
                </ul>
            </div>
        </div>
    </nav>

    <div class="container-modern fade-in">
        <!-- Header -->
        <div style="margin-bottom: 2rem; padding: 2rem; background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%); border-radius: var(--radius); color: white;">
            <h1 style="color: white; margin-bottom: 0.5rem; font-size: 2.5rem;">
                <i class="bi bi-file-earmark-text"></i> Job Post Details
            </h1>
            <p style="color: rgba(255,255,255,0.9); margin: 0;">View detailed information about this job posting</p>
        </div>

        <!-- Job Details Card -->
        <div class="card-modern" style="max-width: 800px; margin: 0 auto;">
            <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 1.5rem;">
                <div class="card-icon" style="background: linear-gradient(135deg, var(--color-primary), #2563eb);">
                    <i class="bi bi-briefcase" style="color: white;"></i>
                </div>
                <div>
                    <h2 style="margin: 0; margin-bottom: 0.25rem; font-size: 1.75rem;">${jobPost.postProfile}</h2>
                    <p style="margin: 0; color: #666; font-size: 0.875rem;">Job ID: ${jobPost.postId}</p>
                </div>
            </div>

            <div style="display: grid; gap: 1.5rem;">
                <div>
                    <div style="font-size: 0.75rem; color: #666; margin-bottom: 0.5rem; font-weight: 600;">
                        <i class="bi bi-file-text"></i> Description
                    </div>
                    <p style="color: var(--color-text); line-height: 1.6; margin: 0;">${jobPost.postDesc}</p>
                </div>

                <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1rem;">
                    <div style="padding: 1rem; background: #f9fafb; border-radius: var(--radius-sm);">
                        <div style="font-size: 0.75rem; color: #666; margin-bottom: 0.5rem; font-weight: 600;">
                            <i class="bi bi-clock-history"></i> Experience Required
                        </div>
                        <div style="font-size: 1.25rem; font-weight: 700; color: var(--color-text);">${jobPost.reqExperience} years</div>
                    </div>
                </div>

                <div>
                    <div style="font-size: 0.75rem; color: #666; margin-bottom: 0.75rem; font-weight: 600;">
                        <i class="bi bi-code-slash"></i> Tech Stack Required
                    </div>
                    <div style="display: flex; flex-wrap: wrap; gap: 0.5rem;">
                        <c:forEach var="tech" items="${jobPost.postTechStack}">
                            <span style="padding: 0.5rem 1rem; background: linear-gradient(135deg, #eff6ff, #dbeafe); color: var(--color-primary); border-radius: var(--radius-sm); font-size: 0.875rem; font-weight: 500;">
                                ${tech}
                            </span>
                        </c:forEach>
                    </div>
                </div>
            </div>

            <div style="margin-top: 2rem; padding-top: 1.5rem; border-top: 1px solid var(--color-border);">
                <a href="viewalljobs" class="btn-modern btn-outline-modern" style="padding: 0.75rem 1.5rem;">
                    <i class="bi bi-arrow-left"></i> Back to Job List
                </a>
            </div>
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
