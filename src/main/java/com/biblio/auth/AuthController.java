package com.biblio.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class AuthController {
  private final JdbcTemplate jdbc;
  public AuthController(JdbcTemplate jdbc){ this.jdbc = jdbc; }

  @PostMapping("/login")
  public Map<String,Object> login(@RequestParam String email, @RequestParam String password){
    var sql = "SELECT contrasena, rol, nombre FROM usuario WHERE email = ?";
    List<java.util.Map<String,Object>> list = jdbc.queryForList(sql, email);
    if(list.isEmpty()) throw new RuntimeException("Credenciales inválidas");
    var row = list.get(0);
    String hash = (String) row.get("CONTRASENA");
    boolean ok;
    if(hash != null && hash.startsWith("$2")) {
      ok = BCrypt.checkpw(password, hash);
    } else {
      ok = password.equals(hash);
    }
    if(!ok) throw new RuntimeException("Credenciales inválidas");
    return Map.of("ok", true, "rol", row.get("ROL"), "nombre", row.get("NOMBRE"));
  }
}
