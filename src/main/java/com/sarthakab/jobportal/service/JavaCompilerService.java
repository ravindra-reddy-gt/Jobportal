package com.sarthakab.jobportal.service;

import org.springframework.stereotype.Service;

import javax.tools.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class JavaCompilerService {

    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir");
    private static final long TIMEOUT_SECONDS = 10; // 10 second timeout for execution

    /**
     * Compile and run Java code
     */
    public CompilationResult compileAndRun(String code, String testCases) {
        CompilationResult result = new CompilationResult();
        
        if (code == null || code.trim().isEmpty()) {
            result.setSuccess(false);
            result.setError("No code provided");
            return result;
        }

        String className = extractClassName(code);
        if (className == null) {
            className = "Solution";
            // Wrap code in a class if not present
            code = wrapCodeInClass(code, className);
        }

        Path tempDir = null;
        try {
            // Create temporary directory
            tempDir = Files.createTempDirectory(Paths.get(TEMP_DIR), "java_compile_" + UUID.randomUUID().toString().substring(0, 8));
            
            // Write Java file
            Path javaFile = tempDir.resolve(className + ".java");
            Files.write(javaFile, code.getBytes());

            // Compile
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                result.setSuccess(false);
                result.setError("Java compiler not available. Make sure you're running with JDK (not JRE).");
                return result;
            }

            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjects(javaFile);

            StringWriter errorWriter = new StringWriter();
            boolean compilationSuccess = compiler.getTask(
                errorWriter,
                fileManager,
                null,
                Arrays.asList("-d", tempDir.toString()),
                null,
                compilationUnits
            ).call();

            fileManager.close();

            if (!compilationSuccess) {
                result.setSuccess(false);
                result.setError(errorWriter.toString());
                return result;
            }

            result.setCompilationOutput("Compilation successful");

            // Run the program
            ProcessBuilder processBuilder = new ProcessBuilder(
                "java",
                "-cp",
                tempDir.toString(),
                className
            );
            processBuilder.directory(tempDir.toFile());
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();
            
            // Handle input if test cases provided
            if (testCases != null && !testCases.trim().isEmpty()) {
                try (PrintWriter writer = new PrintWriter(process.getOutputStream())) {
                    writer.println(testCases);
                    writer.flush();
                }
            }

            // Read output with timeout
            StringBuilder output = new StringBuilder();
            StringBuilder errorOutput = new StringBuilder();
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                 BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                
                boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                
                if (!finished) {
                    process.destroyForcibly();
                    result.setSuccess(false);
                    result.setError("Program execution timed out after " + TIMEOUT_SECONDS + " seconds");
                    return result;
                }

                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
                
                while ((line = errorReader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                }
            }

            int exitCode = process.exitValue();
            
            if (exitCode != 0) {
                result.setSuccess(false);
                result.setError("Program exited with code " + exitCode + "\n" + errorOutput.toString());
                return result;
            }

            result.setSuccess(true);
            result.setOutput(output.toString().trim());
            
        } catch (Exception e) {
            result.setSuccess(false);
            result.setError("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Clean up temporary files
            if (tempDir != null) {
                try {
                    deleteDirectory(tempDir.toFile());
                } catch (Exception e) {
                    System.err.println("Failed to delete temp directory: " + e.getMessage());
                }
            }
        }

        return result;
    }

    /**
     * Extract class name from Java code
     */
    private String extractClassName(String code) {
        // Look for "public class ClassName" or "class ClassName"
        String[] patterns = {
            "public\\s+class\\s+(\\w+)",
            "class\\s+(\\w+)"
        };
        
        for (String pattern : patterns) {
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(code);
            if (m.find()) {
                return m.group(1);
            }
        }
        
        return null;
    }

    /**
     * Wrap code in a class if it's just a method
     */
    private String wrapCodeInClass(String code, String className) {
        // Check if code already has a class
        if (code.contains("class ") || code.contains("public class ")) {
            return code;
        }

        // Wrap in a class with main method
        StringBuilder wrapped = new StringBuilder();
        wrapped.append("public class ").append(className).append(" {\n");
        wrapped.append("    public static void main(String[] args) {\n");
        
        // Indent the code
        String[] lines = code.split("\n");
        for (String line : lines) {
            wrapped.append("        ").append(line).append("\n");
        }
        
        wrapped.append("    }\n");
        wrapped.append("}\n");
        
        return wrapped.toString();
    }

    /**
     * Delete directory recursively
     */
    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }

    /**
     * Result class for compilation and execution
     */
    public static class CompilationResult {
        private boolean success;
        private String output;
        private String error;
        private String compilationOutput;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getOutput() { return output; }
        public void setOutput(String output) { this.output = output; }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }

        public String getCompilationOutput() { return compilationOutput; }
        public void setCompilationOutput(String compilationOutput) { this.compilationOutput = compilationOutput; }
    }
}

