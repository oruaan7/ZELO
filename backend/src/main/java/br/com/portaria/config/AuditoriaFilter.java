package br.com.portaria.config;
import br.com.portaria.entity.RegistroAuditoria; import br.com.portaria.repository.RegistroAuditoriaRepository;
import jakarta.servlet.*; import jakarta.servlet.http.*; import org.springframework.security.core.Authentication; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Component; import org.slf4j.Logger; import org.slf4j.LoggerFactory; import org.springframework.web.filter.OncePerRequestFilter; import java.io.IOException;
@Component
public class AuditoriaFilter extends OncePerRequestFilter {
 private static final Logger log=LoggerFactory.getLogger(AuditoriaFilter.class);
 private final RegistroAuditoriaRepository repo; public AuditoriaFilter(RegistroAuditoriaRepository repo){this.repo=repo;}
 @Override protected boolean shouldNotFilter(HttpServletRequest r){String p=r.getRequestURI();String m=r.getMethod();return !p.startsWith("/api/") || p.startsWith("/api/auth/login") || p.startsWith("/api/auditoria") || !(m.equals("POST")||m.equals("PUT")||m.equals("PATCH")||m.equals("DELETE"));}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  chain.doFilter(req,res); int status=res.getStatus(); if(status<200||status>=300)return;
  Authentication a=SecurityContextHolder.getContext().getAuthentication(); if(a==null||!a.isAuthenticated()||"anonymousUser".equals(a.getName()))return;
  String path=req.getRequestURI().substring(5); String[] parts=path.split("/"); String modulo=parts.length>0?parts[0]:"sistema"; String operacao=switch(req.getMethod()){case "POST"->"CADASTRO/OPERAÇÃO";case "PUT","PATCH"->"ATUALIZAÇÃO";case "DELETE"->"EXCLUSÃO";default->req.getMethod();};
  try { repo.save(new RegistroAuditoria(a.getName(),operacao,modulo,"Operação concluída em "+path,req.getMethod(),path,status)); }
  catch (RuntimeException ex) { log.error("Não foi possível persistir o evento de auditoria para {} {}",req.getMethod(),path,ex); }
 }
}
