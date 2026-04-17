package com.vyapi.okta.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index(Model model, @AuthenticationPrincipal OidcUser user) {
        if (user != null) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("name", user.getFullName());
            // We pass the authorities to the UI so we can hide/show buttons
            model.addAttribute("authorities", user.getAuthorities());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        return "index";
    }

    @GetMapping("/admin-only")
    @ResponseBody
    public String adminPage() {
        return "<h1>Admin Portal</h1><p>Only people in the Okta 'admin' group can see this.</p><a href='/'>Back Home</a>";
    }

    @GetMapping("/user-only")
    @ResponseBody
    public String userPage() {
        return "<h1>User Dashboard</h1><p>Only people in the Okta 'user' group can see this.</p><a href='/'>Back Home</a>";
    }
}
    // @GetMapping("/login")
    // public String home(@AuthenticationPrincipal OidcUser user) {
    //     return "Hello " + user.getFullName();
    // }
    // @GetMapping("/logout")
    // public String logout(@AuthenticationPrincipal OidcUser user) {
    //     return "<h1>Hello " + user.getFullName() + "</h1>" +
    //            "<a href='/logout'>Logout</a>";
    // }
//}