package com.example.transportservice.vehicle.assignment.service;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component
public class DriverClient {
 private final RestClient client;
 public DriverClient(@Value("${services.auth-url}") String base){
  var factory=new SimpleClientHttpRequestFactory(); factory.setConnectTimeout(2000);factory.setReadTimeout(3000);
  client=RestClient.builder().baseUrl(base).requestFactory(factory).build();
 }
 record Driver(Long id,String status){}
 public void requireActive(Long id) {
  if(id==null) throw new IllegalArgumentException("Driver is required");
  var principal=SecurityContextHolder.getContext().getAuthentication();
  if(!(principal instanceof JwtAuthenticationToken jwt)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Authentication required");
  try {
   Driver driver=client.get().uri("/api/auth/drivers/{id}",id).headers(h->h.setBearerAuth(jwt.getToken().getTokenValue())).retrieve().body(Driver.class);
   if(driver==null || !"ACTIVE".equals(driver.status())) throw new IllegalArgumentException("Driver is not active");
  } catch(org.springframework.web.client.HttpClientErrorException.NotFound e){throw new IllegalArgumentException("Driver not found");}
    catch(RestClientException e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Driver validation unavailable");}
 }
}
