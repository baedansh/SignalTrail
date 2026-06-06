package com.signaltrail.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoutePoint {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private Integer pointOrder;
  private String stationCode;
  private String stationName;
  private Double latitude;
  private Double longitude;
  private Double distanceFromSourceKm;
  private String scheduledArrival;
  private String scheduledDeparture;
  private Integer dayNumber;
  @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="train_route_id")
  private TrainRoute trainRoute;
}
