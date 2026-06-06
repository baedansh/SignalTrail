package com.signaltrail.repository;
import com.signaltrail.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface NetworkReportRepository extends JpaRepository<NetworkReport, Long> {
  List<NetworkReport> findByTrainNumberAndCarrier(String trainNumber, Carrier carrier);
  List<NetworkReport> findByCarrier(Carrier carrier);
  List<NetworkReport> findByTrainNumber(String trainNumber);
  List<NetworkReport> findBySnappedTrainNumberAndCarrierAndOnRouteTrue(String trainNumber, Carrier carrier);
}
