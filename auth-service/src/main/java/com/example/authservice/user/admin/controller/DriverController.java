package com.example.authservice.user.admin.controller;
import com.example.authservice.user.admin.dto.*;
import com.example.authservice.user.admin.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/auth/drivers")
public class DriverController {
 private final DriverService service;
 public DriverController(DriverService service){this.service=service;}
 @GetMapping public List<DriverResponse> list(){return service.list();}
 @GetMapping("/{id}") public DriverResponse get(@PathVariable Long id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public DriverResponse create(@Valid @RequestBody CreateDriverRequest req){return service.create(req);}
 @PutMapping("/{id}") public DriverResponse update(@PathVariable Long id,@Valid @RequestBody UpdateDriverRequest req){return service.update(id,req);}
 @PatchMapping("/{id}/status") public DriverResponse status(@PathVariable Long id,@Valid @RequestBody UpdateDriverStatusRequest req){return service.status(id,req.status());}
}
