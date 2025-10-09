package com.example.erp.controller;

import com.example.erp.model.Role;
import com.example.erp.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@CrossOrigin(origins = "http://localhost:8080") // change to your frontend origin/port
public class RoleController {

  private final RoleRepository repo;

  public RoleController(RoleRepository repo) {
    this.repo = repo;
  }

  @GetMapping
  public List<Role> list() {
    return repo.findAll();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Role create(@RequestBody Role role) {
    return repo.save(role);
  }

  @PutMapping("/{id}")
  public Role update(@PathVariable Long id, @RequestBody Role incoming) {
    Role role = repo.findById(id).orElseThrow();
    role.setName(incoming.getName());
    role.setDescription(incoming.getDescription());
    role.setLevel(incoming.getLevel());
    role.setColor(incoming.getColor());
    role.setStatus(incoming.getStatus());
    role.setUserCount(incoming.getUserCount());
    role.setPermissions(incoming.getPermissions());
    return repo.save(role);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    repo.deleteById(id);
  }
}
