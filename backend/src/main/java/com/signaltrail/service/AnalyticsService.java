package com.signaltrail.service;

import com.signaltrail.dto.AnalyticsSummaryResponse;
import com.signaltrail.dto.CarrierComparisonDto;
import com.signaltrail.dto.RouteDeadZoneDto;
import com.signaltrail.entity.NetworkReport;
import com.signaltrail.entity.SignalStatus;
import com.signaltrail.repository.NetworkReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
  private final NetworkReportRepository reportRepository;

  public AnalyticsSummaryResponse summary() {
    var reports = reportRepository.findAll();
    var byCarrier = reports.stream().collect(Collectors.groupingBy(r -> r.getCarrier().name(), Collectors.counting()));
    var avg = reports.stream().collect(Collectors.groupingBy(r -> r.getCarrier().name(), Collectors.averagingInt(NetworkReport::getSignalStrengthDbm)));
    var dead = reports.stream()
        .filter(r -> r.getSignalStatus() == SignalStatus.NO_NETWORK)
        .collect(Collectors.groupingBy(NetworkReport::getTrainNumber, Collectors.counting()));
    return new AnalyticsSummaryResponse(reports.size(), byCarrier, avg, dead);
  }

  public List<CarrierComparisonDto> carrierComparison() {
    var reports = reportRepository.findAll();
    return reports.stream()
        .collect(Collectors.groupingBy(r -> r.getCarrier().name()))
        .entrySet()
        .stream()
        .map(entry -> {
          var carrierReports = entry.getValue();
          long total = carrierReports.size();
          long noNetwork = carrierReports.stream().filter(r -> r.getSignalStatus() == SignalStatus.NO_NETWORK).count();
          double noNetworkPercent = total == 0 ? 0 : (noNetwork * 100.0) / total;
          double avgSignal = carrierReports.stream().mapToInt(NetworkReport::getSignalStrengthDbm).average().orElse(-120);
          long uniqueDevices = carrierReports.stream().map(NetworkReport::getDeviceModel).filter(Objects::nonNull).distinct().count();
          return new CarrierComparisonDto(entry.getKey(), total, noNetwork, round(noNetworkPercent), round(avgSignal), uniqueDevices);
        })
        .sorted(Comparator.comparingLong(CarrierComparisonDto::totalReports).reversed())
        .toList();
  }

  public List<RouteDeadZoneDto> routeDeadZones() {
    var reports = reportRepository.findAll();
    return reports.stream()
        .collect(Collectors.groupingBy(NetworkReport::getTrainNumber))
        .entrySet()
        .stream()
        .map(entry -> {
          long total = entry.getValue().size();
          long deadCount = entry.getValue().stream().filter(r -> r.getSignalStatus() == SignalStatus.NO_NETWORK).count();
          double deadPercent = total == 0 ? 0 : (deadCount * 100.0) / total;
          String severity = deadPercent >= 40 ? "HIGH" : deadPercent >= 20 ? "MEDIUM" : "LOW";
          return new RouteDeadZoneDto(entry.getKey(), total, deadCount, round(deadPercent), severity);
        })
        .sorted(Comparator.comparingDouble(RouteDeadZoneDto::deadZonePercent).reversed())
        .toList();
  }

  private double round(double value) {
    return Math.round(value * 100.0) / 100.0;
  }
}
