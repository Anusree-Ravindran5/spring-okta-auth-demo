package com.vyapi.okta.controller;


import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// @Controller
// public class HomeController {

//     @GetMapping("/")
//     public String index(Model model, @AuthenticationPrincipal OidcUser user) {
//         if (user != null) {
//             model.addAttribute("isLoggedIn", true);
//             model.addAttribute("name", user.getFullName());
//         } else {
//             model.addAttribute("isLoggedIn", false);
//         }
//         // This MUST match your HTML file name (index.html)
//         return "index"; 
//     }
// }
@Controller
public class HomeController {

    @GetMapping("/")
    public String index(Model model, @AuthenticationPrincipal OidcUser user) {
        if (user != null) {
            // If the user exists, we are officially logged in
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("name", user.getFullName());
            return "index"; // Show the page with the Logout button
        }
        
        // If user is null, they are a guest
        model.addAttribute("isLoggedIn", false);
        return "index"; // Show the page with the Login link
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