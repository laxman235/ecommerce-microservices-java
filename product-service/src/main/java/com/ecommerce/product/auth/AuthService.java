package com.ecommerce.product.auth;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import javax.crypto.Mac; import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets; import java.time.Instant; import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
/**
 * WHAT: Register/login with BCrypt-hashed passwords and signed JWT tokens.
 * WHY: Login proves who you are; BCrypt means a leaked store never reveals
 *      plain passwords, and a JWT lets the stateless API verify each request
 *      without a server session (interview point: stateless auth scales).
 * HOW: Users live in a ConcurrentHashMap for now.
 *      TODO: replace with Spring Data JPA + PostgreSQL user table.
 *      JWT = base64url(header).base64url(payload).HMAC-SHA256 signature,
 *      secret from JWT_SECRET env var (change it in production!).
 */
@Service
public class AuthService {
  public record User(String name,String email,String passwordHash){}
  public record AuthResult(String token,String name,String email){}
  private final Map<String,User> users=new ConcurrentHashMap<>();
  private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
  private final String secret=System.getenv().getOrDefault("JWT_SECRET","dev-only-change-me-secret-32chars!!");
  public AuthService(){ // Seeded demo user so Laksh can login immediately.
    users.put("demo@shop.in",new User("Demo Shopper","demo@shop.in",encoder.encode("Demo@123"))); }
  public AuthResult register(String name,String email,String password){
    email=email.trim().toLowerCase();
    if(name.isBlank()||!email.contains("@")||password.length()<6) throw new IllegalArgumentException("Name, valid email and 6+ char password required");
    User u=new User(name.trim(),email,encoder.encode(password));
    if(users.putIfAbsent(email,u)!=null) throw new IllegalArgumentException("Email already registered, please login");
    return new AuthResult(token(u),u.name(),u.email()); }
  public AuthResult login(String email,String password){
    User u=users.get(email.trim().toLowerCase());
    if(u==null||!encoder.matches(password,u.passwordHash())) throw new IllegalArgumentException("Invalid email or password");
    return new AuthResult(token(u),u.name(),u.email()); }
  private String token(User u){ long exp=Instant.now().getEpochSecond()+86400;
    String h=b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
    String pl=b64("{\"sub\":\""+u.email()+"\",\"name\":\""+u.name().replace("\"","")+"\",\"exp\":"+exp+"}");
    return h+"."+pl+"."+sign(h+"."+pl); }
  public boolean valid(String token){ try{ String[] a=token.split("\\.");
    if(a.length!=3||!sign(a[0]+"."+a[1]).equals(a[2])) return false;
    String payload=new String(Base64.getUrlDecoder().decode(a[1]),StandardCharsets.UTF_8);
    long exp=Long.parseLong(payload.replaceAll(".*\"exp\":([0-9]+).*","$1"));
    return exp>Instant.now().getEpochSecond(); }catch(Exception e){return false;} }
  private String sign(String data){ try{ Mac m=Mac.getInstance("HmacSHA256");
    m.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
    return Base64.getUrlEncoder().withoutPadding().encodeToString(m.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }catch(Exception e){throw new IllegalStateException(e);} }
  private String b64(String s){return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));}
}
