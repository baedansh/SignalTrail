package com.signaltrail.controller;

import com.signaltrail.dto.*;
import com.signaltrail.service.TrainRouteService;
import com.signaltrail.service.TrainRunningStatusService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TrainController {
  private final TrainRouteService trainRouteService;
  private final TrainRunningStatusService trainRunningStatusService;

  @Operation(summary = "Get train metadata", description = "Returns train profile with source, destination, distance and schedule duration.")
  @GetMapping("/trains/{trainNumber}")
  public TrainRouteDto get(@PathVariable String trainNumber) {
    return trainRouteService.getByTrainNumber(trainNumber);
  }

  @Operation(summary = "List all trains", description = "Returns all available trains from the active provider.")
  @GetMapping("/trains")
  public List<TrainSearchResultDto> all() {
    return trainRouteService.listAll();
  }

  @Operation(summary = "Get train route points", description = "Returns ordered station points for route rendering and station timeline.")
  @GetMapping("/trains/{trainNumber}/route")
  public List<RoutePointDto> route(@PathVariable String trainNumber) {
    return trainRouteService.route(trainNumber);
  }

  @Operation(summary = "Search trains", description = "Searches trains by number or train name.")
  @GetMapping("/trains/search")
  public List<TrainSearchResultDto> search(@RequestParam String q) {
    return trainRouteService.search(q);
  }

  @Operation(summary = "Get running status", description = "Returns current/simulated running status including current position and next station ETA.")
  @GetMapping("/trains/{trainNumber}/status")
  public TrainRunningStatusDto status(
      @PathVariable String trainNumber,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate journeyDate,
      @RequestParam(required = false) Double progressPercent
  ) {
    return trainRunningStatusService.getStatus(trainNumber, journeyDate, progressPercent);
  }

  @Operation(summary = "Get running status (legacy alias)", description = "Alias for /api/trains/{trainNumber}/status.")
  @GetMapping("/trains/{trainNumber}/running-status")
  public TrainRunningStatusDto runningStatusAlias(
      @PathVariable String trainNumber,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate journeyDate,
      @RequestParam(required = false) Double progressPercent
  ) {
    return trainRunningStatusService.getStatus(trainNumber, journeyDate, progressPercent);
  }

  @PostMapping("/admin/trains")
  public TrainRouteDto create(@RequestBody TrainRouteDto dto) {
    return trainRouteService.createOrUpdate(null, dto);
  }

  @PutMapping("/admin/trains/{id}")
  public TrainRouteDto update(@PathVariable Long id, @RequestBody TrainRouteDto dto) {
    return trainRouteService.createOrUpdate(id, dto);
  }

  @DeleteMapping("/admin/trains/{id}")
  public void delete(@PathVariable Long id) {
    trainRouteService.delete(id);
  }
}
