package com.signaltrail.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MobileTower {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Enumerated(EnumType.STRING) private Carrier carrier;
  @Enumerated(EnumType.STRING) private NetworkType technology;
  private Double latitude;
  private Double longitude;
  private Double rangeKm;
  private String towerCode;
}
