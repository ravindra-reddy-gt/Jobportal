package com.sarthakab.jobportal.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileResourceConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.resume.dir:resumes}")
    private String resumeDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        String location = uploadPath.toUri().toString();
        registry.addResourceHandler("/files/**")
                .addResourceLocations(location)
                .setCachePeriod(3600);
        
        // Add resource handler for resumes directory
        Path resumePath = Paths.get(uploadDir, resumeDir).toAbsolutePath().normalize();
        if (java.nio.file.Files.exists(resumePath)) {
            String resumeLocation = resumePath.toUri().toString();
            registry.addResourceHandler("/resumes/**")
                    .addResourceLocations(resumeLocation)
                    .setCachePeriod(3600);
        }
    }
}
