package com.signaltrail.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NetworkReport {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Enumerated(EnumType.STRING) private Carrier carrier;
  private String deviceModel;
  @Enumerated(EnumType.STRING) private SignalStatus signalStatus;
  private Integer signalStrengthDbm;
  @Enumerated(EnumType.STRING) private NetworkType networkType;
  private Double latitude;
  private Double longitude;
  private String trainNumber;
  private String snappedTrainNumber;
  private Integer snappedSegmentIndex;
  private Double distanceFromRouteKm;
  private Boolean onRoute;
  @Column(length = 500) private String remarks;
  private boolean verified;
  private Instant createdAt;
}
