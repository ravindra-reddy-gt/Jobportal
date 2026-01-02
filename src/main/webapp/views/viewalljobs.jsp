<%@ page contentType="text/html;charset=UTF-8" language="java"%>
<%@ taglib prefix="ab" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page isELIgnored="false"%>
<%@ page import="java.util.List" %>
<%@ page import="com.sarthakab.jobportal.model.JobPost" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Job Post List · NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/modern-styles.css'/>">
    <style>
        .job-card {
            transition: transform 0.2s, box-shadow 0.2s;
        }
        .job-card:hover {
            transform: translateY(-4px);
            box-shadow: var(--shadow-md);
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
                <i class="bi bi-briefcase"></i> Job Post List
            </h1>
            <p style="color: rgba(255,255,255,0.9); margin: 0;">Browse and manage all available job postings</p>
        </div>

        <ab:set var="jobPosts" value="${jobPosts}" />

        <c:if test="${jobPosts == null or empty jobPosts}">
            <div class="card-modern" style="text-align: center; padding: 4rem;">
                <i class="bi bi-inbox" style="font-size: 4rem; color: #d1d5db; margin-bottom: 1rem; display: block;"></i>
                <h3 style="margin-bottom: 0.75rem;">No Job Posts Yet</h3>
                <p style="color: #666; margin-bottom: 2rem;">Create your first job posting to get started</p>
                <a href="addjob" class="btn-modern btn-primary-modern">
                    <i class="bi bi-plus-circle"></i> Add Job Post
                </a>
            </div>
        </c:if>

        <c:if test="${jobPosts != null and !empty jobPosts}">
            <div class="grid-modern">
            <ab:forEach var="jobPost" items="${jobPosts}">
                <div class="card-modern job-card">
                    <div style="display: flex; align-items: start; gap: 1rem; margin-bottom: 1rem;">
                        <div class="card-icon" style="background: linear-gradient(135deg, var(--color-primary), #2563eb);">
                            <i class="bi bi-briefcase" style="color: white;"></i>
                        </div>
                        <div style="flex: 1;">
                            <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 0.75rem; flex-wrap: wrap; gap: 0.5rem;">
                                <div>
                                    <h3 style="margin: 0; margin-bottom: 0.25rem; font-size: 1.25rem;">${jobPost.postProfile}</h3>
                                    <p style="margin: 0; color: #666; font-size: 0.875rem;">Job ID: ${jobPost.postId}</p>
                                </div>
                            </div>
                            <div style="margin-bottom: 0.75rem;">
                                <div style="font-size: 0.75rem; color: #666; margin-bottom: 0.25rem; font-weight: 600;">Description</div>
                                <p style="color: var(--color-text); font-size: 0.875rem; margin: 0; line-height: 1.6;">${jobPost.postDesc}</p>
                            </div>
                            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 0.75rem; margin-bottom: 1rem;">
                                <div style="padding: 0.75rem; background: #f9fafb; border-radius: var(--radius-sm);">
                                    <div style="font-size: 0.75rem; color: #666; margin-bottom: 0.25rem;">Experience</div>
                                    <div style="font-weight: 600; color: var(--color-text);">${jobPost.reqExperience} years</div>
                                </div>
                            </div>
                            <div style="margin-bottom: 1rem;">
                                <div style="font-size: 0.75rem; color: #666; margin-bottom: 0.5rem; font-weight: 600;">Tech Stack</div>
                                <div style="display: flex; flex-wrap: wrap; gap: 0.5rem;">
                                    <ab:forEach var="tech" items="${jobPost.postTechStack}">
                                        <span style="padding: 0.375rem 0.75rem; background: #eff6ff; color: var(--color-primary); border-radius: 20px; font-size: 0.75rem; font-weight: 500;">${tech}</span>
                                    </ab:forEach>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div style="display: flex; gap: 0.5rem; padding-top: 1rem; border-top: 1px solid var(--color-border); flex-wrap: wrap;">
                        <button type="button" class="btn-modern btn-outline-modern" style="flex: 1; justify-content: center; padding: 0.75rem;" onclick="updateJobPost(${jobPost.postId})">
                            <i class="bi bi-pencil"></i> Update
                        </button>
                        <button type="button" class="btn-modern" style="background: var(--color-error); color: white; flex: 1; justify-content: center; padding: 0.75rem;" onclick="deleteJobPost(this)" data-postId="${jobPost.postId}">
                            <i class="bi bi-trash"></i> Delete
                        </button>
                    </div>
                </div>
            </ab:forEach>
            </div>
        </c:if>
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

        function updateJobPost(postId) {
            window.location.href = "/updateJobPost?postId=" + postId;
        }

        function deleteJobPost(button) {
            var postId = button.getAttribute('data-postId');
            if (confirm('Are you sure you want to delete this job post?')) {
                fetch('/deleteJobPost/' + postId, {
                    method: 'DELETE'
                })
                .then(response => {
                    if (response.ok) {
                        location.reload();
                    } else {
                        alert('Error deleting job post');
                    }
                })
                .catch(error => {
                    console.error('Error:', error);
                    alert('Error deleting job post');
                });
            }
        }
    </script>
</body>
</html>
