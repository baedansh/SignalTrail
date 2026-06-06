package com.signaltrail.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrainRoute {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(unique = true, nullable = false) private String trainNumber;
  private String trainName;
  private String sourceStation;
  private String destinationStation;
  private Double totalDistanceKm;
  private Integer scheduledDurationMinutes;
  @Builder.Default
  @OneToMany(mappedBy = "trainRoute", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("pointOrder ASC")
  private List<RoutePoint> points = new ArrayList<>();
}
