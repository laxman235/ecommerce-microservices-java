package com.ecommerce.product.auth;
import jakarta.servlet.*; import jakarta.servlet.http.*;
import org.springframework.stereotype.Component; import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
/** WHAT: Guards write APIs (/api/products POST) with JWT.
 *  WHY: Anyone can browse (GET public), only logged-in users can create/change.
 *  HOW: Checks Authorization: Bearer token before controller; 401 if missing/invalid. */
@Component
public class AuthFilter extends OncePerRequestFilter {
  private final AuthService auth; public AuthFilter(AuthService a){auth=a;}
  protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
      throws ServletException,IOException {
    boolean write=req.getMethod().equals("POST")&&req.getRequestURI().startsWith("/api/products");
    if(write){ String h=req.getHeader("Authorization");
      if(h==null||!h.startsWith("Bearer ")||!auth.valid(h.substring(7))){
        res.setStatus(401); res.setContentType("application/json");
        res.getWriter().write("{\"message\":\"Login required\"}"); return; } }
    chain.doFilter(req,res); }
}
