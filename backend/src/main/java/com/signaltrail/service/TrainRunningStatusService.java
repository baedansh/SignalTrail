package com.signaltrail.service;

import com.signaltrail.dto.TrainRunningStatusDto;
import com.signaltrail.service.provider.TrainDataProviderSelector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class TrainRunningStatusService {
  private final TrainDataProviderSelector selector;

  public TrainRunningStatusDto getStatus(String trainNumber, LocalDate journeyDate, Double progressPercentOverride) {
    LocalDate date = journeyDate == null ? LocalDate.now() : journeyDate;
    return selector.activeProvider().getRunningStatus(trainNumber, date, progressPercentOverride);
  }
}
