-- 근처 검색(대기 콜 목록, 신규 배송의 오퍼 후보 차량)을 위도·경도 범위로 DB에서 먼저 좁히기 위한 인덱스.
-- 상태 + 위도로 범위를 줄이고, 경도·용량·정확한 반경(하버사인)은 남은 행에서 거른다.

-- linter:ignore-online-ddl (대기 상태 배송 요청을 픽업 위도 범위로 찾는 인덱스)
ALTER TABLE delivery_request
    ADD INDEX idx_delivery_request_status_pickup_lat (status, pickup_latitude)
    /*! , ALGORITHM=INPLACE, LOCK=NONE */;

-- linter:ignore-online-ddl (배정 가능한 차량을 위도 범위로 찾는 인덱스)
ALTER TABLE vehicle
    ADD INDEX idx_vehicle_status_lat (status, latitude)
    /*! , ALGORITHM=INPLACE, LOCK=NONE */;
