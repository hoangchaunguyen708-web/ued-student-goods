package vn.ued.student_goods.features.users.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import vn.ued.student_goods.features.users.service.UserDirectoryService;

@Controller
public class StudentDirectoryController {
    private final UserDirectoryService directory;
    public StudentDirectoryController(UserDirectoryService directory) { this.directory = directory; }

    @GetMapping("/students")
    public String search(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("students", directory.search(q));
        model.addAttribute("q", q);
        return "users/students";
    }

    @GetMapping("/students/{id}")
    public String profile(@PathVariable Long id, Model model) {
        var student = directory.getStudent(id);
        model.addAttribute("student", student);
        model.addAttribute("rating", directory.rating(id));
        model.addAttribute("products", directory.publicProducts(id));
        return "users/student-detail";
    }
}
