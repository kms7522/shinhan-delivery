package com.example.shinhandelivery.common.domain;

/**
 * 중심점에서 반경 radiusKm 원을 감싸는 위도·경도 사각형. DB에서 근처 행을 인덱스 범위로 먼저 좁히는 데 쓰고, 정확한 반경 판정은 {@link
 * Location#distanceToKm}(하버사인)으로 다시 한다 — 사각형의 모서리는 원 밖이기 때문이다.
 */
public record GeoBounds(
    double minLatitude, double maxLatitude, double minLongitude, double maxLongitude) {

  /**
   * 위도 1도의 거리(km). 하버사인({@link Location#distanceToKm}, 지구 반지름 6371km) 기준으로는 약 111.19km인데, 일부러 조금 작게
   * 잡아 사각형을 약간 넓힌다 — 반경 경계 바로 안의 지점이 사각형 밖으로 빠지면 안 되기 때문이다(넓어진 만큼은 정확한 반경 판정이 다시 거른다).
   */
  private static final double KM_PER_DEGREE = 110.0;

  public static GeoBounds around(Location center, double radiusKm) {
    double latDelta = radiusKm / KM_PER_DEGREE;
    // 극지방에서 cos(위도)가 0에 가까워지는 것을 막는다(국내 서비스라 실제로는 해당 없음).
    double cosLat = Math.max(Math.cos(Math.toRadians(center.getLatitude())), 0.01);
    double lonDelta = radiusKm / (KM_PER_DEGREE * cosLat);
    return new GeoBounds(
        center.getLatitude() - latDelta,
        center.getLatitude() + latDelta,
        center.getLongitude() - lonDelta,
        center.getLongitude() + lonDelta);
  }
}
