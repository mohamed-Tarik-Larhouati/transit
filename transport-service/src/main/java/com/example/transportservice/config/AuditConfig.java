package com.example.transportservice.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.*;
import org.slf4j.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
@Configuration
public class AuditConfig implements WebMvcConfigurer {
 private static final Logger LOG=LoggerFactory.getLogger("transitflow.audit");
 @Override public void addInterceptors(InterceptorRegistry registry) {
  registry.addInterceptor(new HandlerInterceptor(){
   @Override public void afterCompletion(HttpServletRequest request,HttpServletResponse response,Object handler,Exception exception) {
    var auth=SecurityContextHolder.getContext().getAuthentication();
    if(auth instanceof JwtAuthenticationToken jwt && !request.getMethod().equals("GET") && !request.getMethod().equals("HEAD"))
     LOG.info("actor={} method={} route={} status={}",jwt.getToken().getSubject(),request.getMethod(),request.getRequestURI().replaceAll("[\r\n]",""),response.getStatus());
   }
  }).addPathPatterns("/api/**");
 }
}
