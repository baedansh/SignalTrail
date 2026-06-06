package com.signaltrail.controller;

import com.signaltrail.dto.*;
import com.signaltrail.entity.Carrier;
import com.signaltrail.service.*;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TowerController {
  private final TowerService towerService;

  @Operation(summary = "Get mobile towers", description = "Returns tower inventory filtered by optional carrier.")
  @GetMapping("/towers")
  public List<TowerDto> towers(@RequestParam(required = false) Carrier carrier) {
    return towerService.all(carrier);
  }

  @PostMapping("/admin/towers")
  public TowerDto create(@RequestBody TowerDto dto) {
    return towerService.save(dto);
  }

  @PutMapping("/admin/towers/{id}")
  public TowerDto update(@PathVariable Long id, @RequestBody TowerDto dto) {
    return towerService.save(new TowerDto(id, dto.carrier(), dto.technology(), dto.latitude(), dto.longitude(),
        dto.rangeKm(), dto.towerCode()));
  }

  @DeleteMapping("/admin/towers/{id}")
  public void delete(@PathVariable Long id) {
    towerService.delete(id);
  }
}
