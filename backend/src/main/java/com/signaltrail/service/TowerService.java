package com.signaltrail.service;
import com.signaltrail.dto.TowerDto;import com.signaltrail.entity.*;import com.signaltrail.repository.MobileTowerRepository;
import lombok.RequiredArgsConstructor;import org.springframework.stereotype.Service;import java.util.List;
@Service @RequiredArgsConstructor
public class TowerService {
  private final MobileTowerRepository towerRepository;
  public List<TowerDto> all(Carrier carrier){ var list = carrier==null ? towerRepository.findAll() : towerRepository.findByCarrier(carrier); return list.stream().map(this::map).toList(); }
  public TowerDto save(TowerDto dto){ var t = towerRepository.save(MobileTower.builder().id(dto.id()).carrier(dto.carrier()).technology(dto.technology()).latitude(dto.latitude()).longitude(dto.longitude()).rangeKm(dto.rangeKm()).towerCode(dto.towerCode()).build()); return map(t); }
  public void delete(Long id){ towerRepository.deleteById(id); }
  private TowerDto map(MobileTower t){ return new TowerDto(t.getId(), t.getCarrier(), t.getTechnology(), t.getLatitude(), t.getLongitude(), t.getRangeKm(), t.getTowerCode()); }
}
