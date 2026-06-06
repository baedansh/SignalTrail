package com.signaltrail.util;
public class GeoUtil {
  private static final double EARTH_RADIUS_KM = 6371.0;
  public static double haversine(double lat1, double lon1, double lat2, double lon2) {
    double dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
    double a = Math.pow(Math.sin(dLat / 2), 2) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
    return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(a));
  }

  public static double clamp(double value, double min, double max) {
    return Math.max(min, Math.min(max, value));
  }

  public static double pointToSegmentDistanceKm(
      double pLat, double pLng,
      double aLat, double aLng,
      double bLat, double bLng
  ) {
    double x = pLng;
    double y = pLat;
    double x1 = aLng;
    double y1 = aLat;
    double x2 = bLng;
    double y2 = bLat;

    double dx = x2 - x1;
    double dy = y2 - y1;
    if (dx == 0 && dy == 0) {
      return haversine(pLat, pLng, aLat, aLng);
    }

    double t = ((x - x1) * dx + (y - y1) * dy) / (dx * dx + dy * dy);
    t = clamp(t, 0, 1);
    double projX = x1 + t * dx;
    double projY = y1 + t * dy;
    return haversine(pLat, pLng, projY, projX);
  }

  public static double[] interpolate(
      double aLat, double aLng,
      double bLat, double bLng,
      double ratio
  ) {
    double r = clamp(ratio, 0, 1);
    return new double[]{aLat + (bLat - aLat) * r, aLng + (bLng - aLng) * r};
  }
}
