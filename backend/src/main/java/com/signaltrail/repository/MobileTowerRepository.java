package com.signaltrail.repository;
import com.signaltrail.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MobileTowerRepository extends JpaRepository<MobileTower, Long> { List<MobileTower> findByCarrier(Carrier carrier); }
