package com.ecommerce.product.auth;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
/** WHAT: Auth unit tests. WHY: Login is security-critical, prove demo login,
 *  wrong password rejection and token validation. HOW: Plain unit test, no Spring. */
class AuthServiceTest {
  @Test void demoLoginWorks(){ var a=new AuthService();
    var r=a.login("demo@shop.in","Demo@123"); assertTrue(a.valid(r.token())); }
  @Test void wrongPasswordRejected(){ var a=new AuthService();
    assertThrows(IllegalArgumentException.class,()->a.login("demo@shop.in","wrong")); }
  @Test void registerThenLogin(){ var a=new AuthService();
    a.register("Laksh","laksh@test.in","secret1");
    assertEquals("Laksh",a.login("laksh@test.in","secret1").name()); }
}
