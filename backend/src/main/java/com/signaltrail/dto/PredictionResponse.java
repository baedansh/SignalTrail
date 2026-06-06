package com.signaltrail.dto;
public record PredictionResponse(String message, Double distanceKm, Integer etaMinutes, String zoneType) {}
