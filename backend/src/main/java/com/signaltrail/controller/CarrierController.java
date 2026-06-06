package com.signaltrail.controller;
import com.signaltrail.entity.Carrier;import org.springframework.web.bind.annotation.*;import java.util.Arrays;import java.util.List;
@RestController @RequestMapping("/api/carriers")
public class CarrierController { @GetMapping public List<String> all(){ return Arrays.stream(Carrier.values()).map(Enum::name).toList(); } }
