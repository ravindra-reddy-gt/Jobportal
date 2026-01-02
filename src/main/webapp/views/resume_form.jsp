<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Build Resume - NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/css/modern-styles.css'/>">
    <style>
        .form-section {
            margin-bottom: 2rem;
            padding: 1.5rem;
            background: var(--bg-primary);
            border-radius: var(--radius);
            border-left: 4px solid var(--color-primary);
        }
        .form-section h4 {
            color: var(--color-primary);
            margin-bottom: 1.5rem;
            font-weight: 600;
            display: flex;
            align-items: center;
            gap: 0.5rem;
        }
        .btn-add {
            margin-top: 1rem;
        }
        .dynamic-entry {
            background: white;
            padding: 1rem;
            margin-bottom: 1rem;
            border-radius: var(--radius-sm);
            border: 2px solid var(--color-border);
            position: relative;
            transition: all 0.2s;
        }
        .dynamic-entry:hover {
            border-color: var(--color-primary);
            box-shadow: var(--shadow-sm);
        }
        .btn-remove {
            position: absolute;
            top: 0.75rem;
            right: 0.75rem;
            background: var(--color-error);
            color: white;
            border: none;
            padding: 0.375rem 0.75rem;
            border-radius: var(--radius-sm);
            font-size: 0.875rem;
            cursor: pointer;
        }
        .form-control, .form-select {
            border: 2px solid var(--color-border);
            border-radius: var(--radius-sm);
            padding: 0.75rem 1rem;
            transition: all 0.2s;
        }
        .form-control:focus, .form-select:focus {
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
        <!-- Header -->
        <div style="margin-bottom: 2rem; padding: 2rem; background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%); border-radius: var(--radius); color: white;">
            <div style="display: flex; justify-content: space-between; align-items: start; flex-wrap: wrap; gap: 1rem;">
                <div>
                    <h1 style="color: white; margin-bottom: 0.5rem; font-size: 2.5rem;">
                        <i class="bi bi-file-earmark-text"></i> ${isEdit ? 'Edit' : 'Build'} Your Resume
                    </h1>
                    <p style="color: rgba(255,255,255,0.9); margin: 0;">Create a professional resume to showcase your skills and experience</p>
                </div>
                <a class="btn-modern" style="background: rgba(255,255,255,0.2); color: white; border: 2px solid white; padding: 0.75rem 1.5rem;" href="${pageContext.request.contextPath}/dashboard/user">
                    <i class="bi bi-arrow-left"></i> Back to Dashboard
                </a>
            </div>
        </div>

        <!-- Form Card -->
        <div class="card-modern" style="max-width: 900px; margin: 0 auto;">
            
            <c:if test="${not empty error}">
                <div class="card-modern" style="border-left: 4px solid var(--color-error); margin-bottom: 1.5rem; background: #fef2f2;">
                    <p style="margin: 0; color: #991b1b; font-weight: 500;">${error}</p>
                </div>
            </c:if>

            <form:form modelAttribute="resume" action="${pageContext.request.contextPath}/resume/generate" method="post" id="resumeForm">
                
                <!-- Personal Information -->
                <div class="form-section">
                    <h4><i class="bi bi-person"></i> Personal Information</h4>
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="fullName" class="form-label">Full Name *</label>
                            <form:input path="fullName" class="form-control" id="fullName" required="true" />
                            <form:errors path="fullName" class="text-danger" />
                        </div>
                        <div class="col-md-6 mb-3">
                            <label for="email" class="form-label">Email *</label>
                            <form:input path="email" type="email" class="form-control" id="email" required="true" />
                            <form:errors path="email" class="text-danger" />
                        </div>
                    </div>
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="phone" class="form-label">Phone</label>
                            <form:input path="phone" class="form-control" id="phone" />
                            <form:errors path="phone" class="text-danger" />
                        </div>
                    </div>
                </div>

                <!-- Career Objective -->
                <div class="form-section">
                    <h4><i class="bi bi-bullseye"></i> Career Objective</h4>
                    <div class="mb-3">
                        <label for="careerObjective" class="form-label">Career Objective / Summary</label>
                        <form:textarea path="careerObjective" class="form-control" id="careerObjective" rows="4" placeholder="Write a brief summary of your career goals and objectives..."></form:textarea>
                        <form:errors path="careerObjective" class="text-danger" />
                    </div>
                </div>

                <!-- Education -->
                <div class="form-section">
                    <h4><i class="bi bi-mortarboard"></i> Education</h4>
                    <div id="educationContainer">
                        <div class="dynamic-entry">
                            <div class="row">
                                <div class="col-md-4 mb-3">
                                    <label class="form-label">Degree *</label>
                                    <input type="text" name="education" class="form-control" placeholder="e.g., B.Tech, MCA" required>
                                </div>
                                <div class="col-md-4 mb-3">
                                    <label class="form-label">College/University *</label>
                                    <input type="text" name="education" class="form-control" placeholder="College name" required>
                                </div>
                                <div class="col-md-2 mb-3">
                                    <label class="form-label">Year *</label>
                                    <input type="text" name="education" class="form-control" placeholder="2020" required>
                                </div>
                                <div class="col-md-2 mb-3">
                                    <label class="form-label">Percentage</label>
                                    <input type="text" name="education" class="form-control" placeholder="85%">
                                </div>
                            </div>
                        </div>
                    </div>
                    <button type="button" class="btn-modern btn-outline-modern btn-add" onclick="addEducation()" style="padding: 0.5rem 1rem;">
                        <i class="bi bi-plus-circle"></i> Add Another Education
                    </button>
                </div>

                <!-- Skills -->
                <div class="form-section">
                    <h4><i class="bi bi-code-slash"></i> Skills</h4>
                    <div class="mb-3">
                        <label for="skills" class="form-label">Skills (comma-separated) *</label>
                        <form:input path="skills" class="form-control" id="skills" placeholder="e.g., Java, Spring Boot, MySQL, JavaScript" required="true" />
                        <small class="form-text text-muted">Separate multiple skills with commas</small>
                        <form:errors path="skills" class="text-danger" />
                    </div>
                </div>

                <!-- Work Experience -->
                <div class="form-section">
                    <h4><i class="bi bi-briefcase"></i> Work Experience</h4>
                    <div id="experienceContainer">
                        <div class="dynamic-entry">
                            <div class="row">
                                <div class="col-md-4 mb-3">
                                    <label class="form-label">Company Name</label>
                                    <input type="text" name="workExperience" class="form-control" placeholder="Company name">
                                </div>
                                <div class="col-md-4 mb-3">
                                    <label class="form-label">Role/Position</label>
                                    <input type="text" name="workExperience" class="form-control" placeholder="e.g., Software Developer">
                                </div>
                                <div class="col-md-4 mb-3">
                                    <label class="form-label">Duration</label>
                                    <input type="text" name="workExperience" class="form-control" placeholder="e.g., Jan 2020 - Dec 2022">
                                </div>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Description</label>
                                <textarea name="workExperience" class="form-control" rows="3" placeholder="Describe your responsibilities and achievements..."></textarea>
                            </div>
                        </div>
                    </div>
                    <button type="button" class="btn-modern btn-outline-modern btn-add" onclick="addExperience()" style="padding: 0.5rem 1rem;">
                        <i class="bi bi-plus-circle"></i> Add Another Experience
                    </button>
                </div>

                <!-- Projects -->
                <div class="form-section">
                    <h4><i class="bi bi-folder"></i> Projects</h4>
                    <div id="projectsContainer">
                        <div class="dynamic-entry">
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label class="form-label">Project Title</label>
                                    <input type="text" name="projects" class="form-control" placeholder="Project name">
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label class="form-label">Technologies Used</label>
                                    <input type="text" name="projects" class="form-control" placeholder="e.g., Java, Spring Boot, MySQL">
                                </div>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Description</label>
                                <textarea name="projects" class="form-control" rows="3" placeholder="Describe the project..."></textarea>
                            </div>
                        </div>
                    </div>
                    <button type="button" class="btn-modern btn-outline-modern btn-add" onclick="addProject()" style="padding: 0.5rem 1rem;">
                        <i class="bi bi-plus-circle"></i> Add Another Project
                    </button>
                </div>

                <!-- Achievements -->
                <div class="form-section">
                    <h4><i class="bi bi-trophy"></i> Achievements (Optional)</h4>
                    <div class="mb-3">
                        <label for="achievements" class="form-label">Achievements</label>
                        <form:textarea path="achievements" class="form-control" id="achievements" rows="4" placeholder="List your achievements, awards, certifications, etc..."></form:textarea>
                        <form:errors path="achievements" class="text-danger" />
                    </div>
                </div>

                <div style="display: flex; gap: 0.75rem; margin-top: 2rem; flex-wrap: wrap;">
                    <a href="${pageContext.request.contextPath}/dashboard/user" class="btn-modern btn-outline-modern" style="flex: 1; min-width: 150px; padding: 1rem; justify-content: center;">
                        <i class="bi bi-x-circle"></i> Cancel
                    </a>
                    <button type="submit" class="btn-modern btn-primary-modern" style="flex: 1; min-width: 200px; padding: 1rem; font-size: 1.125rem; justify-content: center;">
                        <i class="bi bi-file-earmark-pdf-fill"></i> Generate Resume PDF
                    </button>
                </div>
            </form:form>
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
        let educationCount = 1;
        let experienceCount = 1;
        let projectCount = 1;

        function addEducation() {
            educationCount++;
            const container = document.getElementById('educationContainer');
            const entry = document.createElement('div');
            entry.className = 'dynamic-entry';
            entry.innerHTML = `
                <button type="button" class="btn-remove" onclick="this.parentElement.remove()">
                    <i class="bi bi-x-circle"></i> Remove
                </button>
                <div class="row">
                    <div class="col-md-4 mb-3">
                        <label class="form-label">Degree</label>
                        <input type="text" name="education" class="form-control" placeholder="e.g., B.Tech, MCA">
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label">College/University</label>
                        <input type="text" name="education" class="form-control" placeholder="College name">
                    </div>
                    <div class="col-md-2 mb-3">
                        <label class="form-label">Year</label>
                        <input type="text" name="education" class="form-control" placeholder="2020">
                    </div>
                    <div class="col-md-2 mb-3">
                        <label class="form-label">Percentage</label>
                        <input type="text" name="education" class="form-control" placeholder="85%">
                    </div>
                </div>
            `;
            container.appendChild(entry);
        }

        function addExperience() {
            experienceCount++;
            const container = document.getElementById('experienceContainer');
            const entry = document.createElement('div');
            entry.className = 'dynamic-entry';
            entry.innerHTML = `
                <button type="button" class="btn-remove" onclick="this.parentElement.remove()">
                    <i class="bi bi-x-circle"></i> Remove
                </button>
                <div class="row">
                    <div class="col-md-4 mb-3">
                        <label class="form-label">Company Name</label>
                        <input type="text" name="workExperience" class="form-control" placeholder="Company name">
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label">Role/Position</label>
                        <input type="text" name="workExperience" class="form-control" placeholder="e.g., Software Developer">
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label">Duration</label>
                        <input type="text" name="workExperience" class="form-control" placeholder="e.g., Jan 2020 - Dec 2022">
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label">Description</label>
                    <textarea name="workExperience" class="form-control" rows="3" placeholder="Describe your responsibilities and achievements..."></textarea>
                </div>
            `;
            container.appendChild(entry);
        }

        function addProject() {
            projectCount++;
            const container = document.getElementById('projectsContainer');
            const entry = document.createElement('div');
            entry.className = 'dynamic-entry';
            entry.innerHTML = `
                <button type="button" class="btn-remove" onclick="this.parentElement.remove()">
                    <i class="bi bi-x-circle"></i> Remove
                </button>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Project Title</label>
                        <input type="text" name="projects" class="form-control" placeholder="Project name">
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Technologies Used</label>
                        <input type="text" name="projects" class="form-control" placeholder="e.g., Java, Spring Boot, MySQL">
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label">Description</label>
                    <textarea name="projects" class="form-control" rows="3" placeholder="Describe the project..."></textarea>
                </div>
            `;
            container.appendChild(entry);
        }

        // Format form data before submission
        document.getElementById('resumeForm').addEventListener('submit', function(e) {
            // Remove existing hidden inputs
            document.querySelectorAll('input[type="hidden"][name="education"], input[type="hidden"][name="workExperience"], input[type="hidden"][name="projects"]').forEach(el => el.remove());
            
            // Format education entries
            const educationInputs = document.querySelectorAll('#educationContainer input[name="education"]');
            const educationEntries = [];
            for (let i = 0; i < educationInputs.length; i += 4) {
                if (educationInputs[i] && educationInputs[i].value.trim()) {
                    const degree = educationInputs[i].value || '';
                    const college = educationInputs[i+1]?.value || '';
                    const year = educationInputs[i+2]?.value || '';
                    const percentage = educationInputs[i+3]?.value || '';
                    educationEntries.push(degree + ' | ' + college + ' | ' + year + ' | ' + percentage);
                }
            }
            // Create hidden input for formatted education
            if (educationEntries.length > 0) {
                educationEntries.forEach(entry => {
                    const hiddenInput = document.createElement('input');
                    hiddenInput.type = 'hidden';
                    hiddenInput.name = 'education';
                    hiddenInput.value = entry;
                    this.appendChild(hiddenInput);
                });
            }

            // Format work experience entries
            const experienceGroups = document.querySelectorAll('#experienceContainer .dynamic-entry');
            const experienceEntries = [];
            experienceGroups.forEach(group => {
                const inputs = group.querySelectorAll('input[name="workExperience"], textarea[name="workExperience"]');
                if (inputs[0] && inputs[0].value.trim()) {
                    const company = inputs[0]?.value || '';
                    const role = inputs[1]?.value || '';
                    const duration = inputs[2]?.value || '';
                    const description = inputs[3]?.value || '';
                    experienceEntries.push('Company: ' + company + '\nRole: ' + role + '\nDuration: ' + duration + '\nDescription: ' + description);
                }
            });
            if (experienceEntries.length > 0) {
                experienceEntries.forEach(entry => {
                    const hiddenInput = document.createElement('input');
                    hiddenInput.type = 'hidden';
                    hiddenInput.name = 'workExperience';
                    hiddenInput.value = entry;
                    this.appendChild(hiddenInput);
                });
            }

            // Format project entries
            const projectGroups = document.querySelectorAll('#projectsContainer .dynamic-entry');
            const projectEntries = [];
            projectGroups.forEach(group => {
                const inputs = group.querySelectorAll('input[name="projects"], textarea[name="projects"]');
                if (inputs[0] && inputs[0].value.trim()) {
                    const title = inputs[0]?.value || '';
                    const technologies = inputs[1]?.value || '';
                    const description = inputs[2]?.value || '';
                    projectEntries.push('Title: ' + title + '\nTechnologies: ' + technologies + '\nDescription: ' + description);
                }
            });
            if (projectEntries.length > 0) {
                projectEntries.forEach(entry => {
                    const hiddenInput = document.createElement('input');
                    hiddenInput.type = 'hidden';
                    hiddenInput.name = 'projects';
                    hiddenInput.value = entry;
                    this.appendChild(hiddenInput);
                });
            }
        });
    </script>
</body>
</html>

