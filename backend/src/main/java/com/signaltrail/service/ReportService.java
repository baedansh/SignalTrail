package com.signaltrail.service;
import com.signaltrail.dto.*;import com.signaltrail.entity.*;import com.signaltrail.exception.NotFoundException;import com.signaltrail.repository.*;
import lombok.RequiredArgsConstructor;import org.springframework.stereotype.Service;import java.time.Instant;import java.util.*;import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class ReportService {
  private final NetworkReportRepository reportRepository;
  private final NetworkHeatmapService heatmapService;
  public NetworkReportResponse submit(NetworkReportRequest req){
    var snapped = heatmapService.nearestSegment(req.trainNumber(), req.latitude(), req.longitude(), 5.0);
    var r = NetworkReport.builder().carrier(req.carrier()).deviceModel(req.deviceModel()).signalStatus(req.signalStatus())
        .signalStrengthDbm(req.signalStrengthDbm()).networkType(req.networkType()).latitude(req.latitude()).longitude(req.longitude())
        .trainNumber(req.trainNumber()).snappedTrainNumber(req.trainNumber()).snappedSegmentIndex(snapped.segmentIndex())
        .distanceFromRouteKm(snapped.distanceKm()).onRoute(snapped.onRoute())
        .remarks(req.remarks()).verified(false).createdAt(Instant.now()).build();
    return toDto(reportRepository.save(r));
  }
  public List<NetworkReportResponse> all(){ return reportRepository.findAll().stream().map(this::toDto).toList(); }
  public NetworkReportResponse verify(Long id, boolean verified){ var r=reportRepository.findById(id).orElseThrow(()->new NotFoundException("Report not found")); r.setVerified(verified); return toDto(reportRepository.save(r)); }
  public void delete(Long id){ reportRepository.deleteById(id); }
  public List<AggregatedBubbleResponse> aggregated(String train, Carrier carrier){
    List<NetworkReport> reports = reportRepository.findByTrainNumberAndCarrier(train, carrier);
    return reports.stream().collect(Collectors.groupingBy(r -> String.format("%.2f_%.2f_%s", r.getLatitude(), r.getLongitude(), r.getSignalStatus())))
      .values().stream().map(group -> {
      NetworkReport first = group.getFirst();
      var avg = group.stream().mapToInt(NetworkReport::getSignalStrengthDbm).average().orElse(-120);
      var common = group.stream().collect(Collectors.groupingBy(NetworkReport::getDeviceModel, Collectors.counting())).entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("Unknown");
      var last = group.stream().map(NetworkReport::getCreatedAt).max(Comparator.naturalOrder()).orElse(Instant.now());
      return new AggregatedBubbleResponse(first.getLatitude(), first.getLongitude(), first.getCarrier(), first.getSignalStatus(), avg, (long)group.size(), common, last);
    }).toList();
  }
  private NetworkReportResponse toDto(NetworkReport r){
    return new NetworkReportResponse(
        r.getId(), r.getCarrier(), r.getDeviceModel(), r.getSignalStatus(), r.getSignalStrengthDbm(),
        r.getNetworkType(), r.getLatitude(), r.getLongitude(), r.getTrainNumber(),
        r.getSnappedTrainNumber(), r.getSnappedSegmentIndex(), r.getDistanceFromRouteKm(), r.getOnRoute(),
        r.getRemarks(), r.isVerified(), r.getCreatedAt()
    );
  }
}
