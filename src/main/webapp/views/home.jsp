<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Job Portal App · NextHire</title>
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
        <div style="margin-bottom: 3rem; padding: 3rem; background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%); border-radius: var(--radius); color: white; text-align: center;">
            <h1 style="color: white; margin-bottom: 1rem; font-size: 3rem;">Job Portal Web App</h1>
            <p style="color: rgba(255,255,255,0.9); font-size: 1.25rem; margin: 0;">Manage and explore job opportunities</p>
        </div>

        <!-- Action Cards -->
        <div class="grid-modern">
            <div class="card-modern">
                <div class="card-icon" style="background: linear-gradient(135deg, #3b82f6, #2563eb);">
                    <i class="bi bi-briefcase" style="color: white;"></i>
                </div>
                <h3 style="margin-bottom: 0.75rem;">View All Job Posts</h3>
                <p style="color: #666; margin-bottom: 1.5rem;">Browse all available job opportunities</p>
                <form action="/viewalljobs" method="get" style="margin: 0;">
                    <button type="submit" class="btn-modern btn-primary-modern" style="width: 100%; justify-content: center;">
                        <i class="bi bi-eye"></i> View Jobs
                    </button>
                </form>
            </div>

            <div class="card-modern">
                <div class="card-icon" style="background: linear-gradient(135deg, #10b981, #059669);">
                    <i class="bi bi-plus-circle" style="color: white;"></i>
                </div>
                <h3 style="margin-bottom: 0.75rem;">Add Job Post</h3>
                <p style="color: #666; margin-bottom: 1.5rem;">Create a new job posting</p>
                <form action="/addjob" method="get" style="margin: 0;">
                    <button type="submit" class="btn-modern btn-accent-modern" style="width: 100%; justify-content: center;">
                        <i class="bi bi-plus-circle-fill"></i> Add Job
                    </button>
                </form>
            </div>

            <div class="card-modern">
                <div class="card-icon" style="background: linear-gradient(135deg, #f59e0b, #d97706);">
                    <i class="bi bi-pencil-square" style="color: white;"></i>
                </div>
                <h3 style="margin-bottom: 0.75rem;">Update Job Post</h3>
                <p style="color: #666; margin-bottom: 1.5rem;">Modify existing job postings</p>
                <form action="/viewalljobs" method="get" style="margin: 0;">
                    <button type="submit" class="btn-modern btn-outline-modern" style="width: 100%; justify-content: center;">
                        <i class="bi bi-pencil"></i> Update Jobs
                    </button>
                </form>
            </div>

            <div class="card-modern">
                <div class="card-icon" style="background: linear-gradient(135deg, #ef4444, #dc2626);">
                    <i class="bi bi-trash" style="color: white;"></i>
                </div>
                <h3 style="margin-bottom: 0.75rem;">Delete Job Post</h3>
                <p style="color: #666; margin-bottom: 1.5rem;">Remove job postings from the system</p>
                <form action="/viewalljobs" method="get" style="margin: 0;">
                    <button type="submit" class="btn-modern" style="background: var(--color-error); color: white; width: 100%; justify-content: center;">
                        <i class="bi bi-trash-fill"></i> Manage Jobs
                    </button>
                </form>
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
