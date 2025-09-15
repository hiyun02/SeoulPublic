package kopo.poly.dto.MajorDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MajorListDTO {
    //리스트조회 응답 변수
    private String totalCount; //전체 검색 결과 수
    private String majorSeq; //학과코드
    private String lClass; //계열
    private String mClass; //학과
    private String facilName; //세부학과명
}
