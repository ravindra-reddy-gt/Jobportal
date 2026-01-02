package com.sarthakab.jobportal;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.UserRepository;

@Controller
@RequestMapping("/hr")
public class HrController {

    private final UserRepository users;

    public HrController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/applicants")
    public String applicants(Model model) {
        List<User> withResumes = users.findByResumePathIsNotNull();
        model.addAttribute("applicants", withResumes);
        return "hr_applicants";
    }
}
