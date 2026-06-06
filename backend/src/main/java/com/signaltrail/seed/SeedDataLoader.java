package com.signaltrail.seed;

import com.signaltrail.entity.*;
import com.signaltrail.repository.*;
import com.signaltrail.util.GeoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Component
@RequiredArgsConstructor
public class SeedDataLoader implements CommandLineRunner {
  private final UserRepository userRepository;
  private final TrainRouteRepository trainRouteRepository;
  private final RoutePointRepository routePointRepository;
  private final MobileTowerRepository towerRepository;
  private final NetworkReportRepository reportRepository;
  private final PasswordEncoder passwordEncoder;

  @Value("${app.seed.admin-email:}")
  private String seedAdminEmail;

  @Value("${app.seed.admin-password:}")
  private String seedAdminPassword;

  @Value("${app.seed.user-email:}")
  private String seedUserEmail;

  @Value("${app.seed.user-password:}")
  private String seedUserPassword;

  @Override
  public void run(String... args) {
    seedUsers();
    seedTrainsAndRoutes();
    seedTowers();
    seedReports();
  }

  private void seedUsers() {
    ensureUser(seedAdminEmail, "Admin User", seedAdminPassword, Role.ADMIN);
    ensureUser(seedUserEmail, "Demo User", seedUserPassword, Role.USER);
  }

  private void ensureUser(String email, String fullName, String rawPassword, Role role) {
    if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
      return;
    }
    Optional<User> existing = userRepository.findByEmail(email);
    if (existing.isPresent()) {
      User user = existing.get();
      user.setFullName(fullName);
      user.setRole(role);
      user.setPassword(passwordEncoder.encode(rawPassword));
      userRepository.save(user);
      return;
    }
    userRepository.save(User.builder()
        .fullName(fullName)
        .email(email)
        .password(passwordEncoder.encode(rawPassword))
        .role(role)
        .build());
  }

  private void seedTrainsAndRoutes() {
    if (routePointRepository.count() > 0) return;
    trainRouteRepository.deleteAll();

    List<StationSeed> northToMumbai = List.of(
        st("LKO", "Lucknow", 26.8467, 80.9462),
        st("CNB", "Kanpur", 26.4499, 80.3319),
        st("JHS", "Jhansi", 25.4484, 78.5685),
        st("BPL", "Bhopal", 23.2599, 77.4126),
        st("ET", "Itarsi", 22.6147, 77.7622),
        st("KNW", "Khandwa", 21.8247, 76.3526),
        st("BSL", "Bhusaval", 21.0455, 75.8011),
        st("NK", "Nashik Road", 19.9975, 73.7898),
        st("KYN", "Kalyan", 19.2403, 73.1305),
        st("CSMT", "Mumbai CSMT", 18.9398, 72.8355)
    );

    List<StationSeed> northToPune = List.of(
        st("LKO", "Lucknow", 26.8467, 80.9462),
        st("CNB", "Kanpur", 26.4499, 80.3319),
        st("JHS", "Jhansi", 25.4484, 78.5685),
        st("BPL", "Bhopal", 23.2599, 77.4126),
        st("ET", "Itarsi", 22.6147, 77.7622),
        st("BSL", "Bhusaval", 21.0455, 75.8011),
        st("KYN", "Kalyan", 19.2403, 73.1305),
        st("PUNE", "Pune", 18.5204, 73.8567)
    );

    List<StationSeed> northToDelhi = List.of(
        st("LKO", "Lucknow", 26.8467, 80.9462),
        st("CNB", "Kanpur", 26.4499, 80.3319),
        st("ETW", "Etawah", 26.7855, 79.0210),
        st("AGC", "Agra Cantt", 27.1767, 78.0081),
        st("GWL", "Gwalior", 26.2183, 78.1828),
        st("NDLS", "New Delhi", 28.6139, 77.2090)
    );

    seedTrain("11055", "Lucknow Mumbai Express", "Lucknow", "Mumbai", northToMumbai, 1440);
    seedTrain("12103", "Lucknow Pune Superfast", "Lucknow", "Pune", northToPune, 1320);
    seedTrain("12533", "Kanpur Mumbai Mail", "Kanpur", "Mumbai", northToMumbai.subList(1, northToMumbai.size()), 1260);
    seedTrain("14163", "Kanpur Pune Express", "Kanpur", "Pune", northToPune.subList(1, northToPune.size()), 1200);
    seedTrain("12229", "Lucknow Delhi SF", "Lucknow", "New Delhi", northToDelhi, 520);
    seedTrain("12034", "Kanpur Delhi Intercity", "Kanpur", "New Delhi", northToDelhi.subList(1, northToDelhi.size()), 380);

    seedTrain("12951", "Mumbai Rajdhani", "Mumbai", "New Delhi", List.of(
        st("MMCT", "Mumbai Central", 19.0760, 72.8777), st("BPL", "Bhopal", 23.2599, 77.4126), st("NDLS", "New Delhi", 28.6139, 77.2090)
    ), 980);
    seedTrain("12627", "Karnataka Express", "Bengaluru", "New Delhi", List.of(
        st("SBC", "Bengaluru", 12.9716, 77.5946), st("SC", "Secunderabad", 17.4399, 78.4983), st("NGP", "Nagpur", 21.1458, 79.0882), st("NDLS", "New Delhi", 28.6139, 77.2090)
    ), 1600);
    seedTrain("12301", "Howrah Rajdhani", "Howrah", "New Delhi", List.of(
        st("HWH", "Howrah", 22.5958, 88.2636), st("DHN", "Dhanbad", 23.7957, 86.4304), st("CNB", "Kanpur", 26.4499, 80.3319), st("NDLS", "New Delhi", 28.6139, 77.2090)
    ), 1220);
    seedTrain("11077", "Jhelum Extension Demo", "Pune", "Lucknow", List.of(
        st("PUNE", "Pune", 18.5204, 73.8567), st("KYN", "Kalyan", 19.2403, 73.1305), st("BSL", "Bhusaval", 21.0455, 75.8011), st("LKO", "Lucknow", 26.8467, 80.9462)
    ), 1280);
  }

  private void seedTrain(String number, String name, String source, String dest, List<StationSeed> stations, int durationMinutes) {
    TrainRoute train = TrainRoute.builder()
        .trainNumber(number)
        .trainName(name)
        .sourceStation(source)
        .destinationStation(dest)
        .scheduledDurationMinutes(durationMinutes)
        .totalDistanceKm(calculateTotalDistance(stations))
        .build();

    double cumulativeDistance = 0;
    for (int i = 0; i < stations.size(); i++) {
      StationSeed s = stations.get(i);
      if (i > 0) {
        StationSeed prev = stations.get(i - 1);
        cumulativeDistance += GeoUtil.haversine(prev.lat(), prev.lng(), s.lat(), s.lng());
      }
      String hhmm = String.format("%02d:%02d", (6 + ((i * 2) % 18)) % 24, (i * 11) % 60);
      train.getPoints().add(RoutePoint.builder()
          .pointOrder(i + 1)
          .stationCode(s.code())
          .stationName(s.name())
          .latitude(s.lat())
          .longitude(s.lng())
          .distanceFromSourceKm(round(cumulativeDistance))
          .scheduledArrival(hhmm)
          .scheduledDeparture(hhmm)
          .dayNumber((i / 6) + 1)
          .trainRoute(train)
          .build());
    }

    trainRouteRepository.save(train);
  }

  private double calculateTotalDistance(List<StationSeed> stations) {
    double total = 0;
    for (int i = 1; i < stations.size(); i++) {
      total += GeoUtil.haversine(stations.get(i - 1).lat(), stations.get(i - 1).lng(), stations.get(i).lat(), stations.get(i).lng());
    }
    return round(total);
  }

  private void seedTowers() {
    if (towerRepository.count() > 0) return;
    towerRepository.saveAll(List.of(
        tower(Carrier.JIO, NetworkType.FIVE_G, 26.80, 80.90, 4.5, "JIO-LKO-112"),
        tower(Carrier.AIRTEL, NetworkType.FOUR_G, 26.42, 80.36, 6.0, "AIR-CNB-089"),
        tower(Carrier.VI, NetworkType.FOUR_G, 25.46, 78.53, 5.2, "VI-JHS-143"),
        tower(Carrier.BSNL, NetworkType.THREE_G, 23.24, 77.40, 8.1, "BSN-BPL-033"),
        tower(Carrier.JIO, NetworkType.FOUR_G, 21.82, 76.35, 5.7, "JIO-KNW-201"),
        tower(Carrier.AIRTEL, NetworkType.FIVE_G, 19.99, 73.79, 3.8, "AIR-NK-302"),
        tower(Carrier.VI, NetworkType.FOUR_G, 19.24, 73.13, 4.6, "VI-KYN-221"),
        tower(Carrier.BSNL, NetworkType.THREE_G, 28.61, 77.20, 7.0, "BSN-NDLS-091")
    ));
  }

  private void seedReports() {
    if (reportRepository.count() > 0) return;
    Random random = new Random(42);
    List<TrainRoute> trains = trainRouteRepository.findAll();
    List<String> devices = List.of("Samsung M34", "iPhone 14", "OnePlus 11R", "Redmi Note 12", "Moto G84", "Realme Narzo 70", "Pixel 8", "iPhone 13");

    List<NetworkReport> reports = new ArrayList<>();
    for (TrainRoute train : trains) {
      List<RoutePoint> points = routePointRepository.findByTrainRoute_TrainNumberOrderByPointOrderAsc(train.getTrainNumber());
      if (points.size() < 2) continue;

      for (int i = 0; i < 35; i++) {
        int seg = random.nextInt(points.size() - 1);
        RoutePoint from = points.get(seg);
        RoutePoint to = points.get(seg + 1);
        double ratio = random.nextDouble();
        double[] geo = GeoUtil.interpolate(from.getLatitude(), from.getLongitude(), to.getLatitude(), to.getLongitude(), ratio);

        Carrier carrier = Carrier.values()[random.nextInt(Carrier.values().length)];
        SignalStatus status = weightedStatus(random);
        int signal = status == SignalStatus.GOOD ? -68 - random.nextInt(18) : status == SignalStatus.WEAK ? -95 - random.nextInt(18) : -118 - random.nextInt(15);
        NetworkType networkType = status == SignalStatus.NO_NETWORK ? NetworkType.NONE : random.nextBoolean() ? NetworkType.FOUR_G : NetworkType.FIVE_G;

        reports.add(NetworkReport.builder()
            .carrier(carrier)
            .deviceModel(devices.get(random.nextInt(devices.size())))
            .signalStatus(status)
            .signalStrengthDbm(signal)
            .networkType(networkType)
            .latitude(geo[0])
            .longitude(geo[1])
            .trainNumber(train.getTrainNumber())
            .snappedTrainNumber(train.getTrainNumber())
            .snappedSegmentIndex(seg)
            .distanceFromRouteKm(round(random.nextDouble() * 1.8))
            .onRoute(true)
            .remarks(status == SignalStatus.NO_NETWORK ? "Dead pocket near rural/forest stretch" : status == SignalStatus.WEAK ? "Weak coverage with intermittent packet loss" : "Stable coverage")
            .verified(random.nextDouble() > 0.18)
            .createdAt(Instant.now().minus(random.nextInt(25), ChronoUnit.DAYS).minus(random.nextInt(23), ChronoUnit.HOURS))
            .build());
      }
    }

    reportRepository.saveAll(reports);
  }

  private SignalStatus weightedStatus(Random random) {
    int pick = random.nextInt(100);
    if (pick < 30) return SignalStatus.NO_NETWORK;
    if (pick < 63) return SignalStatus.WEAK;
    return SignalStatus.GOOD;
  }

  private StationSeed st(String code, String name, double lat, double lng) { return new StationSeed(code, name, lat, lng); }
  private MobileTower tower(Carrier c, NetworkType t, double lat, double lng, double range, String code) { return MobileTower.builder().carrier(c).technology(t).latitude(lat).longitude(lng).rangeKm(range).towerCode(code).build(); }
  private double round(double v) { return Math.round(v * 100.0) / 100.0; }

  private record StationSeed(String code, String name, double lat, double lng) {}
}
