package com.signaltrail.service.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrainDataProviderSelector {
  private final DemoTrainDataProvider demoTrainDataProvider;
  private final ExternalTrainDataProvider externalTrainDataProvider;

  @Value("${app.train-data-provider:DEMO}")
  private String providerType;

  @Value("${app.indian-rail-api-key:}")
  private String apiKey;

  public TrainDataProvider activeProvider() {
    if ("EXTERNAL".equalsIgnoreCase(providerType) && apiKey != null && !apiKey.isBlank()) {
      return externalTrainDataProvider;
    }
    return demoTrainDataProvider;
  }
}
