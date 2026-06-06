package com.signaltrail.repository;
import com.signaltrail.entity.TrainRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TrainRouteRepository extends JpaRepository<TrainRoute, Long> {
  Optional<TrainRoute> findByTrainNumber(String trainNumber);
  List<TrainRoute> findByTrainNumberContainingIgnoreCaseOrTrainNameContainingIgnoreCase(String numberQuery, String nameQuery);
}
