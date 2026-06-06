export type Carrier = 'JIO' | 'AIRTEL' | 'VI' | 'BSNL';
export type SignalStatus = 'GOOD' | 'WEAK' | 'NO_NETWORK' | 'UNKNOWN';

export interface TrainSearchResult {
  trainNumber: string;
  trainName: string;
  sourceStation: string;
  destinationStation: string;
  totalDistanceKm: number;
  scheduledDurationMinutes: number;
}

export interface RoutePoint {
  pointOrder: number;
  stationCode: string;
  stationName: string;
  latitude: number;
  longitude: number;
  distanceFromSourceKm: number;
  scheduledArrival: string;
  scheduledDeparture: string;
  dayNumber: number;
}

export interface TrainProfile {
  id: number;
  trainNumber: string;
  trainName: string;
  sourceStation: string;
  destinationStation: string;
  totalDistanceKm: number;
  scheduledDurationMinutes: number;
  points: RoutePoint[];
}

export interface TrainRunningStatus {
  trainNumber: string;
  journeyDate: string;
  currentLat: number;
  currentLng: number;
  currentSegmentIndex: number;
  lastStation: string;
  nextStation: string;
  delayMinutes: number;
  speedKmph: number;
  journeyProgressPercent: number;
  etaToNextStationMinutes: number;
  statusText: string;
}

export interface RouteHeatmapSegment {
  segmentIndex: number;
  fromLat: number;
  fromLng: number;
  toLat: number;
  toLng: number;
  status: SignalStatus;
  avgSignalDbm: number;
  reportCount: number;
  confidence: number;
  distanceFromSourceKm: number;
  nearestStation: string;
}

export interface RouteAlerts {
  currentStatus: SignalStatus;
  nextDeadZoneDistanceKm: number | null;
  nextDeadZoneEtaMinutes: number | null;
  networkReturnDistanceKm: number | null;
  networkReturnEtaMinutes: number | null;
  message: string;
}

export interface Bubble {
  latitude: number;
  longitude: number;
  carrier: Carrier;
  signalStatus: SignalStatus;
  averageSignalStrength: number;
  reportCount: number;
  mostCommonDevice: string;
  lastReportedTime: string;
}

export interface Tower {
  id: number;
  carrier: Carrier;
  technology: string;
  latitude: number;
  longitude: number;
  rangeKm: number;
  towerCode: string;
}
