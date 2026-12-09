package com.example.gameflixapp.controller;

import com.example.gameflixapp.dto.AuthResponse;
import com.example.gameflixapp.dto.LoginRequest;
import com.example.gameflixapp.dto.LibraryGameResponse;
import com.example.gameflixapp.dto.RegisterRequest;
import com.example.gameflixapp.entity.Game;
import com.example.gameflixapp.entity.User;
import com.example.gameflixapp.service.AuthService;
import com.example.gameflixapp.service.GameService;
import com.example.gameflixapp.service.LibraryService;
import com.example.gameflixapp.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
public class PageController {
    private static final String TOKEN_SESSION_KEY = "gameflixAccessToken";

    private final AuthService authService;
    private final GameService gameService;
    private final LibraryService libraryService;
    private final UserRepository userRepository;
    private final JwtDecoder jwtDecoder;

    public PageController(AuthService authService, GameService gameService, LibraryService libraryService,
                          UserRepository userRepository, JwtDecoder jwtDecoder) {
        this.authService = authService;
        this.gameService = gameService;
        this.libraryService = libraryService;
        this.userRepository = userRepository;
        this.jwtDecoder = jwtDecoder;
    }

    @GetMapping({"/", "/login"})
    public String loginPage(HttpSession session) {
        return currentUser(session) == null ? "login" : "redirect:/home";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        try {
            AuthResponse response = authService.login(new LoginRequest(email, password));
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(TOKEN_SESSION_KEY, response.accessToken());
            return "redirect:/home";
        } catch (ResponseStatusException ex) {
            model.addAttribute("error", "Email or password was not recognized.");
            model.addAttribute("email", email);
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        model.addAttribute("registerRequest", new RegisterRequest(null, null, null, null, null));
        return currentUser(session) == null ? "register" : "redirect:/home";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest form, BindingResult errors,
                           Model model, HttpSession session) {
        if (currentUser(session) != null) return "redirect:/home";
        if (errors.hasErrors()) return "register";
        try {
            authService.register(form);
            return "redirect:/login?registered";
        } catch (ResponseStatusException ex) {
            model.addAttribute("error", "That email or username is already registered.");
            return "register";
        }
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        User user = requireUser(session);
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        model.addAttribute("gameCount", libraryService.getLibrary(user.getEmail()).size());
        model.addAttribute("games", gameService.listGames().stream().limit(4).toList());
        return "home";
    }

    @GetMapping("/library")
    public String library(HttpSession session, Model model) {
        User user = requireUser(session);
        if (user == null) return "redirect:/login";
        List<LibraryGameResponse> library = libraryService.getLibrary(user.getEmail());
        model.addAttribute("user", user);
        model.addAttribute("library", library);
        return "library";
    }

    @PostMapping("/library/add")
    public String addToLibrary(@RequestParam Long gameId, HttpSession session, RedirectAttributes flash) {
        User user = requireUser(session);
        if (user == null) return "redirect:/login";
        try {
            libraryService.addGame(user.getEmail(), gameId);
            flash.addFlashAttribute("notice", "Game added to your library.");
        } catch (ResponseStatusException ex) {
            flash.addFlashAttribute("notice", ex.getStatusCode().value() == 409
                    ? "That game is already in your library." : "Game could not be added.");
        }
        return "redirect:/games";
    }

    @PostMapping("/library/remove")
    public String removeFromLibrary(@RequestParam Long gameId, HttpSession session, RedirectAttributes flash) {
        User user = requireUser(session);
        if (user == null) return "redirect:/login";
        libraryService.removeGame(user.getEmail(), gameId);
        flash.addFlashAttribute("notice", "Game removed from your library.");
        return "redirect:/library";
    }

    @GetMapping("/games")
    public String games(HttpSession session, Model model) {
        User user = requireUser(session);
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        model.addAttribute("games", gameService.listGames());
        model.addAttribute("libraryIds", libraryService.getLibrary(user.getEmail()).stream()
                .map(LibraryGameResponse::gameId).toList());
        return "games";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private User requireUser(HttpSession session) {
        Jwt jwt = currentJwt(session);
        if (jwt == null) return null;
        return userRepository.findByEmail(jwt.getSubject()).orElse(null);
    }

    private User currentUser(HttpSession session) {
        return requireUser(session);
    }

    private Jwt currentJwt(HttpSession session) {
        Object token = session.getAttribute(TOKEN_SESSION_KEY);
        if (!(token instanceof String value)) return null;
        try {
            return jwtDecoder.decode(value);
        } catch (JwtException ex) {
            session.invalidate();
            return null;
        }
    }

}
