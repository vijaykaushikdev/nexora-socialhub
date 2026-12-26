package com.nexora;
import java.util.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import static org.springframework.security.config.Customizer.withDefaults;

@SpringBootApplication
@RestController
@RequestMapping("/api")
public class SocialHub {
 public static void main(String[] args){SpringApplication.run(SocialHub.class,args);}
 private final JdbcTemplate db;
 public SocialHub(JdbcTemplate db){this.db=db;}
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
 return http.authorizeHttpRequests(a->a.requestMatchers("/p/**").permitAll().anyRequest().authenticated()).httpBasic(withDefaults())
 .csrf(c->c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())).build();
 }
 @GetMapping("/csrf") public String csrf(org.springframework.security.web.csrf.CsrfToken token){return token.getToken();}
 record Entry(String kind,String title,String detail){}
 @GetMapping("/entries") public List<Map<String,Object>> list(){return db.queryForList("select * from entries order by id desc");}
 @PostMapping("/entries") public void add(@RequestBody Entry e){
 if(e.kind()==null || !Set.of("card","link","draft","contact").contains(e.kind()) || e.title()==null || e.title().isBlank() || e.title().length()>200 || e.detail()==null || e.detail().length()>4000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 if(e.kind().equals("link")) {try {var u=java.net.URI.create(e.detail()); if(!"https".equals(u.getScheme()) || u.getHost()==null) throw new IllegalArgumentException();}catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"HTTPS URL required");}}
 db.update("insert into entries(kind,title,detail) values (?,?,?)",e.kind(),e.title(),e.detail());
 }
 @DeleteMapping("/entries/{id}") public void remove(@PathVariable long id){db.update("delete from entries where id=?",id);}
}
