package com.signaltrail.dto;
import com.signaltrail.entity.*;
import jakarta.validation.constraints.*;
public record NetworkReportRequest(@NotNull Carrier carrier, @NotBlank String deviceModel, @NotNull SignalStatus signalStatus,
                                   @NotNull @Min(-140) @Max(-30) Integer signalStrengthDbm, @NotNull NetworkType networkType,
                                   @NotNull @DecimalMin(value="6.0") @DecimalMax(value="37.0") Double latitude,
                                   @NotNull @DecimalMin(value="68.0") @DecimalMax(value="98.0") Double longitude,
                                   @NotBlank String trainNumber, String remarks) {}
