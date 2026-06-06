package com.signaltrail.dto;
import com.signaltrail.entity.*;
import jakarta.validation.constraints.*;
public record TowerDto(Long id, Carrier carrier, NetworkType technology, @NotNull Double latitude, @NotNull Double longitude,
                       @NotNull Double rangeKm, String towerCode) {}
