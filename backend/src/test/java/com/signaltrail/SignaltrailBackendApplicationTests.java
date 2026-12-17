package com.signaltrail;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.signaltrail.service.*;
import com.signaltrail.dto.*;
import com.signaltrail.entity.Carrier;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
class SignaltrailBackendApplicationTests {
    @Test
    void measuresFromCurrentPositionAndSkipsGreenBeforeOutage() {
        var routes = mock(TrainRouteService.class);
        var service = new NetworkHeatmapService(routes, null) {
            @Override
            public java.util.List<RouteHeatmapSegmentDto> routeHeatmap(String number, Carrier carrier) {
                return java.util.stream.IntStream.range(0, 4).mapToObj(i ->
                    new RouteHeatmapSegmentDto(i, 0., 0., 0., 0., i == 2 ? "NO_NETWORK" : "GOOD",
                        -80., 1L, 1., i * 10., "Station")).toList();
            }
        };
        when(routes.route("A")).thenReturn(java.util.stream.IntStream.rangeClosed(0, 4)
            .mapToObj(i -> new RoutePointDto(i, "A", "Station", 0., 0., i * 10., "", "", 1)).toList());
        var alert = service.routeAlerts("A", Carrier.JIO, 0, 60., 10.);
        assertEquals(16., alert.nextDeadZoneDistanceKm());
        assertEquals(26, alert.networkReturnEtaMinutes());
        assertEquals(6., service.routeAlerts("A", Carrier.JIO, 2, 60., 60.).networkReturnDistanceKm());
    }

	@Test
	void sanity() {
		assertTrue(true);
	}

}
