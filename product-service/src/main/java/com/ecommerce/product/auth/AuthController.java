package com.ecommerce.product.auth;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import java.util.Map;
/** WHAT: POST /api/auth/register and /api/auth/login.
 *  WHY: Frontend login page needs these two public endpoints.
 *  HOW: Returns {token,name,email}; frontend stores token and sends
 *       Authorization: Bearer <token> on write APIs. */
@RestController @RequestMapping("/api/auth")
public class AuthController {
  private final AuthService auth; public AuthController(AuthService a){auth=a;}
  public record AuthRequest(String name,String email,String password){}
  @PostMapping("/register") public ResponseEntity<?> register(@RequestBody AuthRequest r){
    try{return ResponseEntity.ok(auth.register(r.name()==null?"":r.name(),r.email(),r.password()));}
    catch(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("message",e.getMessage()));} }
  @PostMapping("/login") public ResponseEntity<?> login(@RequestBody AuthRequest r){
    try{return ResponseEntity.ok(auth.login(r.email(),r.password()));}
    catch(IllegalArgumentException e){return ResponseEntity.status(401).body(Map.of("message",e.getMessage()));} }
}
