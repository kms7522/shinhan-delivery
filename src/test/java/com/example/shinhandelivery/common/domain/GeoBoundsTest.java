package com.example.shinhandelivery.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GeoBoundsTest {

  private static final Location SEOUL_CITY_HALL = Location.of(37.5665, 126.9780);

  private static boolean contains(GeoBounds bounds, Location point) {
    return point.getLatitude() >= bounds.minLatitude()
        && point.getLatitude() <= bounds.maxLatitude()
        && point.getLongitude() >= bounds.minLongitude()
        && point.getLongitude() <= bounds.maxLongitude();
  }

  /** 중심에서 bearingDeg 방향으로 distanceKm 떨어진 지점(구면 공식). */
  private static Location move(Location from, double bearingDeg, double distanceKm) {
    double r = 6371.0;
    double lat1 = Math.toRadians(from.getLatitude());
    double lon1 = Math.toRadians(from.getLongitude());
    double brng = Math.toRadians(bearingDeg);
    double d = distanceKm / r;
    double lat2 =
        Math.asin(Math.sin(lat1) * Math.cos(d) + Math.cos(lat1) * Math.sin(d) * Math.cos(brng));
    double lon2 =
        lon1
            + Math.atan2(
                Math.sin(brng) * Math.sin(d) * Math.cos(lat1),
                Math.cos(d) - Math.sin(lat1) * Math.sin(lat2));
    return Location.of(Math.toDegrees(lat2), Math.toDegrees(lon2));
  }

  @ParameterizedTest
  @ValueSource(doubles = {0, 45, 90, 135, 180, 225, 270, 315})
  @DisplayName("반경 안의 지점은 어느 방향이든 사각형 안에 들어간다(DB에서 미리 좁혀도 놓치지 않는다)")
  void pointsWithinRadiusAreInsideBounds(double bearing) {
    GeoBounds bounds = GeoBounds.around(SEOUL_CITY_HALL, 3.0);

    Location justInside = move(SEOUL_CITY_HALL, bearing, 2.9999);

    assertThat(justInside.distanceToKm(SEOUL_CITY_HALL)).isLessThan(3.0);
    assertThat(contains(bounds, justInside)).isTrue();
  }

  @Test
  @DisplayName("반경보다 확실히 먼 지점은 사각형 밖이다")
  void farPointsAreOutsideBounds() {
    GeoBounds bounds = GeoBounds.around(SEOUL_CITY_HALL, 3.0);

    assertThat(contains(bounds, move(SEOUL_CITY_HALL, 0, 5.0))).isFalse();
    assertThat(contains(bounds, move(SEOUL_CITY_HALL, 90, 5.0))).isFalse();
    assertThat(contains(bounds, Location.of(35.1796, 129.0756))).isFalse(); // 부산
  }
}
