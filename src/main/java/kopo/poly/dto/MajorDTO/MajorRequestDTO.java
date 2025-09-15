package kopo.poly.dto.MajorDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MajorRequestDTO {

    private String svcCode; //리스트, 상세조회 구분
    private String univSe; //전체, 대학, 전문대학 구분
    private String subject; //학과 계열
    private String thisPage; //현재 페이지
    private String perPage; //한 페이지 당 건수
    private String searchTitle; //검색어
    private String majorSeq; //학과코드(상세조회에서만 사용)

}
