<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Coding Question · NextHire</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/css/modern-styles.css'/>">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/codemirror/5.65.2/codemirror.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/codemirror/5.65.2/theme/monokai.min.css">
    <style>
        .code-card {
            border: 2px solid var(--color-primary);
            border-radius: var(--radius);
            padding: 2rem;
            margin-bottom: 2rem;
            background: linear-gradient(135deg, #eff6ff, #dbeafe);
        }
        .question-type {
            display: inline-block;
            padding: 0.5rem 1rem;
            border-radius: 20px;
            font-size: 0.75rem;
            font-weight: 600;
            margin-bottom: 1rem;
            background-color: var(--color-primary);
            color: white;
        }
        .progress-bar-container {
            margin-bottom: 2rem;
        }
        .progress-bar {
            height: 12px;
            border-radius: var(--radius-sm);
            background: #e5e7eb;
            overflow: hidden;
        }
        .progress-fill {
            height: 100%;
            background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
            border-radius: var(--radius-sm);
            transition: width 0.3s;
        }
        .CodeMirror {
            border: 2px solid var(--color-border);
            border-radius: var(--radius-sm);
            font-size: 14px;
            height: 400px;
        }
        .test-cases {
            background-color: #f9fafb;
            border: 2px solid var(--color-border);
            border-radius: var(--radius-sm);
            padding: 1rem;
            margin-top: 1rem;
        }
        .output-card {
            margin-top: 1.5rem;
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
        <div style="margin-bottom: 2rem; padding: 1.5rem; background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%); border-radius: var(--radius); color: white;">
            <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem;">
                <div>
                    <h1 style="color: white; margin-bottom: 0.5rem; font-size: 2rem;">💻 Coding Question</h1>
                    <p style="color: rgba(255,255,255,0.9); margin: 0;">Write and test your solution</p>
                </div>
                <span style="padding: 0.5rem 1rem; background: rgba(255,255,255,0.2); color: white; border-radius: var(--radius-sm); font-size: 0.875rem; font-weight: 500;">
                    Question ${currentQuestionNumber} of ${totalQuestions}
                </span>
            </div>
        </div>

        <c:if test="${not empty session.jobRole}">
            <div class="card-modern" style="border-left: 4px solid var(--color-primary); margin-bottom: 1.5rem; background: #eff6ff;">
                <p style="margin: 0; color: #1e40af; font-weight: 500;">
                    <i class="bi bi-briefcase"></i> <strong>Job Role:</strong> ${session.jobRole}
                </p>
            </div>
        </c:if>

        <!-- Progress Bar -->
        <div class="progress-bar-container">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.5rem;">
                <span style="font-size: 0.875rem; color: #666; font-weight: 500;">Progress</span>
                <span style="font-size: 0.875rem; color: #666; font-weight: 600;">${currentQuestionNumber} / ${totalQuestions}</span>
            </div>
            <div class="progress-bar">
                <div class="progress-fill" style="width: ${(currentQuestionNumber / totalQuestions) * 100}%"></div>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="card-modern" style="border-left: 4px solid var(--color-error); margin-bottom: 1.5rem; background: #fef2f2;">
                <p style="margin: 0; color: #991b1b; font-weight: 500;">${error}</p>
            </div>
        </c:if>

        <!-- Question Card -->
        <div class="code-card">
            <span class="question-type">CODING</span>
            <h2 style="margin: 0; font-size: 1.5rem; line-height: 1.6; color: var(--color-text);">${question.question}</h2>
            
            <c:if test="${not empty question.testCases}">
                <div class="test-cases">
                    <strong style="color: var(--color-text); margin-bottom: 0.5rem; display: block;">Test Cases:</strong>
                    <pre style="white-space: pre-wrap; margin: 0; color: #666; font-family: 'Courier New', monospace; font-size: 0.875rem;">${question.testCases}</pre>
                </div>
            </c:if>
        </div>

        <!-- Code Editor -->
        <form action="<c:url value='/interview/answer/${session.id}/${question.id}'/>" method="post" id="codeForm">
            <div class="card-modern" style="margin-bottom: 1.5rem;">
                <label for="code" style="display: block; font-weight: 600; color: var(--color-text); margin-bottom: 0.75rem; font-size: 1rem;">
                    <i class="bi bi-code-square"></i> Write Your Solution
                    <span style="font-weight: 400; color: #666; font-size: 0.875rem;">(Java code)</span>
                </label>
                <textarea class="form-control" id="code" name="code" rows="20" required><c:choose><c:when test="${not empty question.userCode}">${question.userCode}</c:when><c:otherwise>public class Solution {
    public static void main(String[] args) {
        // Your code here
    }
}</c:otherwise></c:choose></textarea>
            </div>

            <div style="display: flex; justify-content: space-between; gap: 0.75rem; flex-wrap: wrap;">
                <a href="<c:url value='/interview/start'/>" class="btn-modern btn-outline-modern" style="flex: 1; min-width: 150px; padding: 1rem; justify-content: center;">
                    <i class="bi bi-x-circle"></i> Cancel
                </a>
                <div style="display: flex; gap: 0.75rem; flex: 1; min-width: 300px;">
                    <button type="button" class="btn-modern" style="background: var(--color-success); color: white; flex: 1; padding: 1rem; justify-content: center;" onclick="runCode()">
                        <i class="bi bi-play-circle-fill"></i> Run Code
                    </button>
                    <button type="submit" class="btn-modern btn-primary-modern" style="flex: 1; padding: 1rem; font-size: 1.125rem; justify-content: center;">
                        <i class="bi bi-check-circle-fill"></i> Submit Solution
                    </button>
                </div>
            </div>
        </form>

        <!-- Output Area -->
        <div id="outputArea" class="output-card" style="display: none;">
            <div class="card-modern">
                <div style="display: flex; align-items: center; gap: 0.75rem; margin-bottom: 1rem;">
                    <div class="card-icon" style="background: linear-gradient(135deg, #3b82f6, #2563eb);">
                        <i class="bi bi-terminal" style="color: white;"></i>
                    </div>
                    <h3 style="margin: 0;">Output</h3>
                </div>
                <div id="outputContent"></div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/codemirror/5.65.2/codemirror.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/codemirror/5.65.2/mode/clike/clike.min.js"></script>
    <script>
        window.addEventListener('scroll', function() {
            const navbar = document.querySelector('.navbar-modern');
            if (window.scrollY > 50) {
                navbar.classList.add('scrolled');
            } else {
                navbar.classList.remove('scrolled');
            }
        });

        // Initialize CodeMirror
        var editor = CodeMirror.fromTextArea(document.getElementById("code"), {
            lineNumbers: true,
            mode: "text/x-java",
            theme: "monokai",
            indentUnit: 4,
            indentWithTabs: false,
            lineWrapping: true
        });

        // Run code function
        function runCode() {
            var code = editor.getValue();
            var outputArea = document.getElementById("outputArea");
            var outputContent = document.getElementById("outputContent");
            
            outputArea.style.display = "block";
            outputContent.innerHTML = "<div style='text-align: center; padding: 2rem;'><div class='spinner-border' role='status' style='color: var(--color-primary);'><span class='visually-hidden'>Loading...</span></div><p style='margin-top: 1rem; color: #666;'>Compiling and running code...</p></div>";
            
            // Send AJAX request to compile and run
            fetch('<c:url value="/interview/run-code"/>', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: 'code=' + encodeURIComponent(code) + '&testCases=' + encodeURIComponent('${question.testCases != null ? question.testCases : ""}')
            })
            .then(response => response.json())
            .then(data => {
                var html = '';
                if (data.success) {
                    html += '<div class="card-modern" style="border-left: 4px solid var(--color-success); background: #f0fdf4; margin-bottom: 1rem;"><p style="margin: 0; color: #065f46; font-weight: 500;"><strong>Compilation:</strong> ' + (data.compilationOutput || 'Success') + '</p></div>';
                    html += '<div class="card-modern" style="border-left: 4px solid var(--color-primary); background: #eff6ff;"><p style="margin: 0; color: #1e40af; font-weight: 500;"><strong>Output:</strong></p><pre style="margin-top: 0.5rem; color: #666; font-family: \'Courier New\', monospace; white-space: pre-wrap;">' + (data.output || 'No output') + '</pre></div>';
                } else {
                    html += '<div class="card-modern" style="border-left: 4px solid var(--color-error); background: #fef2f2;"><p style="margin: 0; color: #991b1b; font-weight: 500;"><strong>Error:</strong></p><pre style="margin-top: 0.5rem; color: #991b1b; font-family: \'Courier New\', monospace; white-space: pre-wrap;">' + (data.error || 'Unknown error') + '</pre></div>';
                }
                outputContent.innerHTML = html;
            })
            .catch(error => {
                outputContent.innerHTML = '<div class="card-modern" style="border-left: 4px solid var(--color-error); background: #fef2f2;"><p style="margin: 0; color: #991b1b; font-weight: 500;">Error: ' + error.message + '</p></div>';
            });
        }
    </script>
</body>
</html>
