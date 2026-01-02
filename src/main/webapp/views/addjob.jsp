<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ page contentType="text/html;charset=UTF-8" language="java"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page isELIgnored="false"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Post a New Job · NextHire</title>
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
        .form-control, .form-select {
            width: 100%;
            padding: 0.75rem 1rem;
            border: 2px solid var(--color-border);
            border-radius: var(--radius-sm);
            font-family: 'Poppins', sans-serif;
            font-size: 1rem;
            transition: all 0.2s;
            background: white;
        }
        .form-control:focus, .form-select:focus {
            outline: none;
            border-color: var(--color-primary);
            box-shadow: 0 0 0 3px rgba(25, 118, 210, 0.1);
        }
        .form-select[multiple] {
            min-height: 200px;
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
                <i class="bi bi-plus-circle"></i> Post a New Job
            </h1>
            <p style="color: rgba(255,255,255,0.9); margin: 0;">Create a new job posting to attract talent</p>
        </div>

        <!-- Form Card -->
        <div class="card-modern" style="max-width: 800px; margin: 0 auto;">
            <form:form action="handleForm" method="post" modelAttribute="jobPost">
                <div class="form-group">
                    <label for="postId" class="form-label">
                        <i class="bi bi-hash"></i> Post ID *
                    </label>
                    <input type="text" class="form-control" id="postId" name="postId" required>
                </div>

                <div class="form-group">
                    <label for="postProfile" class="form-label">
                        <i class="bi bi-briefcase"></i> Post Profile *
                    </label>
                    <input type="text" class="form-control" id="postProfile" name="postProfile" required>
                </div>

                <div class="form-group">
                    <label for="postDesc" class="form-label">
                        <i class="bi bi-file-text"></i> Post Description *
                    </label>
                    <textarea class="form-control" id="postDesc" name="postDesc" rows="4" required></textarea>
                </div>

                <div class="form-group">
                    <label for="reqExperience" class="form-label">
                        <i class="bi bi-clock-history"></i> Required Experience (years) *
                    </label>
                    <input type="number" class="form-control" id="reqExperience" name="reqExperience" required>
                </div>

                <div class="form-group">
                    <label for="postTechStack" class="form-label">
                        <i class="bi bi-code-slash"></i> Tech Stack * (Hold Ctrl/Cmd to select multiple)
                    </label>
                    <select multiple class="form-select" id="postTechStack" name="postTechStack" required>
                        <option value="Java">Java</option>
                        <option value="JavaScript">JavaScript</option>
                        <option value="Python">Python</option>
                        <option value="Spring Boot">Spring Boot</option>
                        <option value="React">React</option>
                        <option value="Node.js">Node.js</option>
                        <option value="MySQL">MySQL</option>
                        <option value="MongoDB">MongoDB</option>
                        <option value="Docker">Docker</option>
                        <option value="Kubernetes">Kubernetes</option>
                        <option value="AWS">AWS</option>
                        <option value="Azure">Azure</option>
                        <option value="TypeScript">TypeScript</option>
                        <option value="Angular">Angular</option>
                        <option value="Vue.js">Vue.js</option>
                        <option value="Django">Django</option>
                        <option value="Flask">Flask</option>
                        <option value="Swift">Swift</option>
                        <option value="Kotlin">Kotlin</option>
                        <option value="Go">Go</option>
                        <option value="Rust">Rust</option>
                        <option value="PHP">PHP</option>
                        <option value="HTML5">HTML5</option>
                        <option value="CSS3">CSS3</option>
                        <option value="GraphQL">GraphQL</option>
                        <option value="TensorFlow">TensorFlow</option>
                        <option value="PyTorch">PyTorch</option>
                        <option value="Jenkins">Jenkins</option>
                        <option value="DevOps">DevOps</option>
                        <option value="Machine Learning">Machine Learning</option>
                        <option value="Artificial Intelligence">Artificial Intelligence</option>
                        <option value="Cybersecurity">Cybersecurity</option>
                        <option value="Scrum">Scrum</option>
                        <option value="Agile">Agile</option>
                        <option value="Kanban">Kanban</option>
                    </select>
                    <div style="font-size: 0.75rem; color: #666; margin-top: 0.5rem;">
                        <i class="bi bi-info-circle"></i> Select one or more technologies required for this position
                    </div>
                </div>

                <div style="display: flex; gap: 0.75rem; margin-top: 2rem; flex-wrap: wrap;">
                    <button type="submit" class="btn-modern btn-primary-modern" style="flex: 1; min-width: 200px; padding: 1rem; font-size: 1.125rem; justify-content: center;">
                        <i class="bi bi-check-circle-fill"></i> Submit Job Post
                    </button>
                    <a href="viewalljobs" class="btn-modern btn-outline-modern" style="flex: 1; min-width: 200px; padding: 1rem; justify-content: center;">
                        <i class="bi bi-arrow-left"></i> Cancel
                    </a>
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
    </script>
</body>
</html>
