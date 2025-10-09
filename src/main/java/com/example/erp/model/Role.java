package com.example.erp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "roles")
public class Role {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  private String name;

  private String description;

  // you use level and color in the UI
  private Integer level;           // e.g., 1..5
  private String color;            // e.g., "bg-red-500"

  // optional fields used by UI cards
  private Integer userCount = 0;   // display only
  private String status = "active";

  // keep it simple for now
  @ElementCollection
  @CollectionTable(name = "role_permissions", joinColumns = @JoinColumn(name = "role_id"))
  @Column(name = "permission")
  private List<String> permissions = new ArrayList<>();

  public Role() {}

  // getters/setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getName() { return name; }
  public void setName(String name) { this.name = name; }

  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }

  public Integer getLevel() { return level; }
  public void setLevel(Integer level) { this.level = level; }

  public String getColor() { return color; }
  public void setColor(String color) { this.color = color; }

  public Integer getUserCount() { return userCount; }
  public void setUserCount(Integer userCount) { this.userCount = userCount; }

  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }

  public List<String> getPermissions() { return permissions; }
  public void setPermissions(List<String> permissions) { this.permissions = permissions; }
}
