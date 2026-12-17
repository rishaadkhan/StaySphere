package com.rishaad.staybooking.staysphere.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Redirects the API root path to the interactive Swagger UI documentation.
 */
@Controller
public class RootRedirectController {

    @GetMapping("/")
    public String redirectToSwaggerUi() {
        return "redirect:swagger-ui.html";
    }
}
