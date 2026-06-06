package com.signaltrail.controller;
import com.signaltrail.dto.*;import com.signaltrail.entity.Carrier;import com.signaltrail.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;import lombok.RequiredArgsConstructor;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Operation;
import java.time.Instant;import java.util.*;import java.util.concurrent.ConcurrentHashMap;
@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class ReportController { private final ReportService reportService;
  private static final Map<String, List<Instant>> REPORT_TIMELINE = new ConcurrentHashMap<>();
  @Operation(summary = "Submit network report", description = "Creates a crowdsourced report with rate limiting by IP.")
  @PostMapping("/reports") public NetworkReportResponse submit(@Valid @RequestBody NetworkReportRequest req, HttpServletRequest request){
    String ip = Optional.ofNullable(request.getRemoteAddr()).orElse("unknown");
    Instant now = Instant.now();
    List<Instant> timeline = REPORT_TIMELINE.computeIfAbsent(ip, k -> new ArrayList<>());
    timeline.removeIf(t -> t.isBefore(now.minusSeconds(60)));
    if (timeline.size() >= 10) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many reports from this IP");
    timeline.add(now);
    return reportService.submit(req);
  }
  @Operation(summary = "List all reports", description = "Returns all reports (admin/ops usage).")
  @GetMapping("/reports") public List<NetworkReportResponse> all(){ return reportService.all(); }
  @Operation(summary = "Get aggregated bubbles", description = "Returns map bubble clusters for train and carrier.")
  @GetMapping("/reports/aggregated") public List<AggregatedBubbleResponse> agg(@RequestParam String trainNumber,@RequestParam Carrier carrier){ return reportService.aggregated(trainNumber, carrier); }
  @PutMapping("/admin/reports/{id}/verify") public NetworkReportResponse verify(@PathVariable Long id, @RequestParam boolean verified){ return reportService.verify(id, verified); }
  @DeleteMapping("/admin/reports/{id}") public void delete(@PathVariable Long id){ reportService.delete(id); }
}
