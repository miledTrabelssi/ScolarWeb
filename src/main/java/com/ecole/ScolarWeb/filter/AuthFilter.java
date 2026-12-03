package com.ecole.ScolarWeb.filter;

import com.ecole.ScolarWeb.model.Utilisateur;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> ADMIN_SEULEMENT = Set.of("/filieres", "/modules", "/dashboard");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String chemin = request.getServletPath();
        boolean publique = chemin.equals("/login") || chemin.startsWith("/css/");

        HttpSession session = request.getSession(false);   // do not create one
        Utilisateur utilisateur = session == null ? null : (Utilisateur) session.getAttribute("utilisateur");

        if (publique) {
            chain.doFilter(req, res);
            return;
        }
        if (utilisateur == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (ADMIN_SEULEMENT.contains(chemin) && !"ADMIN".equals(utilisateur.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Object flash = session.getAttribute("flash");      // show a flash message only once
        if (flash != null) {
            request.setAttribute("flash", flash);
            session.removeAttribute("flash");
        }
        chain.doFilter(req, res);
    }
}