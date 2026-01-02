<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Resume Generated - NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/css/modern-styles.css'/>">
</head>
<body>
    <!-- Modern Navbar -->
    <nav class="navbar-modern">
        <div class="container-modern" style="max-width: 1400px; padding: 0 2rem;">
            <div style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/home">
                    <i class="bi bi-briefcase-fill"></i> NextHire
                </a>
                <ul class="navbar-nav" style="flex-direction: row;">
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/dashboard/user">Dashboard</a></li>
                    <li style="display: flex; align-items: center; gap: 1rem;">
                        <form action="${pageContext.request.contextPath}/logout" method="post" style="margin: 0;">
                            <button class="btn-modern btn-outline-modern" type="submit" style="padding: 0.5rem 1rem;">Logout</button>
                        </form>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <div class="container-modern fade-in">
        <!-- Success Card -->
        <div class="card-modern" style="max-width: 700px; margin: 0 auto; text-align: center;">
            <div style="font-size: 5rem; color: var(--color-success); margin-bottom: 1.5rem;">
                <i class="bi bi-check-circle-fill"></i>
            </div>
            <h1 style="margin-bottom: 1rem; font-size: 2.5rem;">Resume Generated Successfully!</h1>
            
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

            <c:if test="${not empty resume}">
                <p style="color: #666; font-size: 1.125rem; margin-bottom: 2rem;">Your professional resume has been generated and saved.</p>
                
                <div style="display: flex; gap: 0.75rem; justify-content: center; flex-wrap: wrap; margin-bottom: 2rem;">
                    <c:if test="${not empty downloadUrl}">
                        <a href="${downloadUrl}" class="btn-modern btn-primary-modern" download style="padding: 1rem 1.5rem;">
                            <i class="bi bi-download"></i> Download Resume PDF
                        </a>
                    </c:if>
                    
                    <c:if test="${not empty previewUrl}">
                        <a href="${previewUrl}" class="btn-modern btn-outline-modern" target="_blank" style="padding: 1rem 1.5rem;">
                            <i class="bi bi-eye"></i> Preview Resume
                        </a>
                    </c:if>
                    
                    <a href="${pageContext.request.contextPath}/resume/build" class="btn-modern btn-outline-modern" style="padding: 1rem 1.5rem;">
                        <i class="bi bi-pencil"></i> Edit Resume
                    </a>
                </div>

                <div class="card-modern" style="background: #f9fafb; margin-top: 2rem; text-align: left;">
                    <h3 style="margin-bottom: 1rem; font-size: 1.25rem;">Resume Details</h3>
                    <div style="display: grid; gap: 0.75rem;">
                        <div><strong>Name:</strong> <span style="color: #666;">${resume.fullName}</span></div>
                        <div><strong>Email:</strong> <span style="color: #666;">${resume.email}</span></div>
                        <c:if test="${not empty resume.phone}">
                            <div><strong>Phone:</strong> <span style="color: #666;">${resume.phone}</span></div>
                        </c:if>
                        <c:if test="${not empty resume.filePath}">
                            <div><strong>File:</strong> <span style="color: #666;">${resume.filePath}</span></div>
                        </c:if>
                    </div>
                </div>

                <!-- QR Code Section -->
                <c:if test="${not empty qrCodeImage}">
                    <div class="card-modern" style="margin-top: 2rem; text-align: center; background: linear-gradient(135deg, #eff6ff, #dbeafe);">
                        <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 1.5rem; justify-content: center;">
                            <div class="card-icon" style="background: linear-gradient(135deg, var(--color-primary), #2563eb);">
                                <i class="bi bi-qr-code-scan" style="color: white;"></i>
                            </div>
                            <h3 style="margin: 0; font-size: 1.5rem;">📱 Scan to View Resume Online</h3>
                        </div>
                        <div style="display: flex; flex-direction: column; align-items: center;">
                            <img src="${qrCodeImage}" alt="QR Code" style="width: 200px; height: 200px; border: 3px solid white; padding: 1rem; background: white; border-radius: var(--radius); box-shadow: var(--shadow-md);" />
                            <p style="margin-top: 1.5rem; margin-bottom: 0.5rem; color: #1e40af; font-weight: 600; font-size: 1rem;">
                                Scan this QR code with your phone camera
                            </p>
                            <p style="color: #666; font-size: 0.875rem; margin-bottom: 1rem;">to view your resume online</p>
                            <c:if test="${not empty qrCodeUrl}">
                                <a href="${qrCodeUrl}" target="_blank" class="btn-modern btn-primary-modern" style="padding: 0.75rem 1.5rem;">
                                    <i class="bi bi-link-45deg"></i> Open Resume URL
                                </a>
                            </c:if>
                        </div>
                    </div>
                </c:if>
            </c:if>

            <div style="margin-top: 2rem;">
                <a href="${pageContext.request.contextPath}/dashboard/user" class="btn-modern btn-outline-modern" style="padding: 0.75rem 1.5rem;">
                    <i class="bi bi-arrow-left"></i> Back to Dashboard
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

