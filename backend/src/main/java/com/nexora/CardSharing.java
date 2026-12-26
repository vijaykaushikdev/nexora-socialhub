package com.nexora;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.*;
import org.springframework.web.util.HtmlUtils;

@RestController
public class CardSharing {
 private final JdbcTemplate db;
 public CardSharing(JdbcTemplate db){this.db=db;}
 @PostMapping("/api/cards/{id}/share")
 public String publish(@PathVariable long id){
 var rows=db.queryForList("update entries set share_token=coalesce(share_token,?) where id=? and kind='card' returning share_token",UUID.randomUUID(),id);
 if(rows.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND);
 return "/p/"+rows.get(0).get("share_token");
 }
 @DeleteMapping("/api/cards/{id}/share")
 public void unpublish(@PathVariable long id){db.update("update entries set share_token=null where id=? and kind='card'",id);}
 @GetMapping(value="/p/{token}",produces="text/html;charset=UTF-8")
 public ResponseEntity<String> card(@PathVariable UUID token){
 var rows=db.queryForList("select title,detail from entries where share_token=? and kind='card'",token);
 if(rows.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND);
 var row=rows.get(0);
 String name=HtmlUtils.htmlEscape((String)row.get("title")),detail=HtmlUtils.htmlEscape((String)row.get("detail"));
 String html="<!doctype html><html lang='en'><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>"+name+"</title><style>body{background:#edf3fc;font:17px system-ui;color:#18304e;padding:24px}main{max-width:420px;margin:8vh auto;background:white;border-radius:20px;padding:32px;border-top:12px solid #315da8;overflow-wrap:anywhere}p{white-space:pre-wrap}a{color:#315da8}</style><main><small>NEXORA SOCIALHUB</small><h1>"+name+"</h1><p>"+detail+"</p><a href='/p/"+token+"/contact.vcf'>Save contact</a></main></html>";
 return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header("X-Robots-Tag","noindex, nofollow").body(html);
 }
 static String escapeVcard(String s){return s.replace("\\","\\\\").replace("\r\n","\\n").replace("\r","\\n").replace("\n","\\n").replace(";","\\;").replace(",","\\,");}
 @GetMapping("/p/{token}/contact.vcf")
 public ResponseEntity<String> vcard(@PathVariable UUID token){
 var rows=db.queryForList("select title,detail from entries where share_token=? and kind='card'",token);
 if(rows.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND);
 var row=rows.get(0);
 String name=escapeVcard((String)row.get("title")),detail=escapeVcard((String)row.get("detail"));
 return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header("Content-Disposition","attachment; filename=contact.vcf").contentType(MediaType.parseMediaType("text/vcard;charset=UTF-8")).body("BEGIN:VCARD\r\nVERSION:3.0\r\nFN:"+name+"\r\nN:"+name+";;;;\r\nNOTE:"+detail+"\r\nEND:VCARD\r\n");
 }
}
