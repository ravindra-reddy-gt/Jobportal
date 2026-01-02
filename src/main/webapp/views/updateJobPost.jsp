<%@ page import="com.sarthakab.jobportal.model.JobPost" %>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page isELIgnored="false" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Update Job Post · NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/modern-styles.css'/>">
    <style>
        .form-group {
            margin-bottom: 1.5rem;
        }
        .form-label {
            display: block;
            font-weight: 600;
            color: var(--color-text);
            margin-bottom: 0.5rem;
            font-size: 0.875rem;
        }
        .form-control {
            width: 100%;
            padding: 0.75rem 1rem;
            border: 2px solid var(--color-border);
            border-radius: var(--radius-sm);
            font-family: 'Poppins', sans-serif;
            font-size: 1rem;
            transition: all 0.2s;
            background: white;
        }
        .form-control:focus {
            outline: none;
            border-color: var(--color-primary);
            box-shadow: 0 0 0 3px rgba(25, 118, 210, 0.1);
        }
        .form-control[readonly] {
            background: #f9fafb;
            color: #666;
            cursor: not-allowed;
        }
    </style>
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
                <i class="bi bi-pencil-square"></i> Update Job Post
            </h1>
            <p style="color: rgba(255,255,255,0.9); margin: 0;">Modify job posting details</p>
        </div>

        <!-- Form Card -->
        <div class="card-modern" style="max-width: 800px; margin: 0 auto;">
            <c:set var="postId" value="${param.postId}" />
            <c:set var="jobPost" value="${jobPost}" />

            <form action="/updateJob" method="post">
                <input type="hidden" name="postId" value="${postId}">
                
                <div class="form-group">
                    <label for="postProfile" class="form-label">
                        <i class="bi bi-briefcase"></i> Post Profile *
                    </label>
                    <input type="text" class="form-control" id="postProfile" name="postProfile" value="${jobPost.postProfile}" required>
                </div>

                <div class="form-group">
                    <label for="postDesc" class="form-label">
                        <i class="bi bi-file-text"></i> Description *
                    </label>
                    <textarea class="form-control" id="postDesc" name="postDesc" rows="6" required>${jobPost.postDesc}</textarea>
                </div>

                <div class="form-group">
                    <label for="reqExperience" class="form-label">
                        <i class="bi bi-clock-history"></i> Experience Required (years) *
                    </label>
                    <input type="number" class="form-control" id="reqExperience" name="reqExperience" value="${jobPost.reqExperience}" required>
                </div>

                <div class="form-group">
                    <label for="postTechStack" class="form-label">
                        <i class="bi bi-code-slash"></i> Tech Stack Required *
                    </label>
                    <input type="text" class="form-control" id="postTechStack" name="postTechStack" value="${jobPost.postTechStack}" required>
                    <div style="font-size: 0.75rem; color: #666; margin-top: 0.5rem;">
                        <i class="bi bi-info-circle"></i> Enter technologies separated by commas
                    </div>
                </div>

                <div style="display: flex; gap: 0.75rem; margin-top: 2rem; flex-wrap: wrap;">
                    <button type="submit" class="btn-modern btn-primary-modern" style="flex: 1; min-width: 200px; padding: 1rem; font-size: 1.125rem; justify-content: center;">
                        <i class="bi bi-check-circle-fill"></i> Update Job
                    </button>
                    <a href="viewalljobs" class="btn-modern btn-outline-modern" style="flex: 1; min-width: 200px; padding: 1rem; justify-content: center;">
                        <i class="bi bi-arrow-left"></i> Cancel
                    </a>
                </div>
            </form>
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
