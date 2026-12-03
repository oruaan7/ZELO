package br.com.portaria.config;

import br.com.portaria.service.JwtService;
import br.com.portaria.service.UsuarioDetailsService;
import br.com.portaria.repository.UsuarioRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService; private final UsuarioDetailsService users; private final UsuarioRepository usuarios;
    public JwtAuthenticationFilter(JwtService jwtService, UsuarioDetailsService users, UsuarioRepository usuarios) { this.jwtService = jwtService; this.users = users; this.usuarios = usuarios; }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(7);
            try {
                String username = jwtService.extrairUsername(token);
                if (username != null) {
                    UserDetails user = users.loadUserByUsername(username);
                    var conta = usuarios.findByUsernameIgnoreCase(username).orElseThrow();
                    if (jwtService.validar(token, user.getUsername(), conta.getTokenVersion())) {
                        var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (RuntimeException ignored) { SecurityContextHolder.clearContext(); }
        }
        chain.doFilter(request, response);
    }
}
