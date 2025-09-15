package kopo.poly.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MapDTO {

    private String x; //X 좌표값, 경위도인 경우 경도(longitude)
    private String y; //Y 좌표값, 경위도인 경우 위도(latitude)

}
