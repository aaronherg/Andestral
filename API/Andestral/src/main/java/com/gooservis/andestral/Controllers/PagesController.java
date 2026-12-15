package com.gooservis.andestral.Controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PagesController {

    @GetMapping({"/pages", "/pages/"})
    public void pages(HttpServletRequest request, HttpServletResponse response) throws Exception {
        if (!request.getRequestURI().endsWith("/")) {
            response.sendRedirect(request.getContextPath() + "/pages/");
            return;
        }
        request.getRequestDispatcher("/pages/index.html").forward(request, response);
    }
}
