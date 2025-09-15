package kopo.poly.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CollegeDTO {

    private String collegeSeq;
    private String nameKor;//학교명
    private String cate1Name;// 학교 종류
    private String branch;//본분교
    private String state;//학교 상태
    private String type;//설립
    private String addKor;//주소
    private String tel;//전화번호
    private String fax;//팩스번호
    private String hp;//홈페이지
    private MapDTO point; //위도, 경도 좌표

    //사용자 주소로부터의 대학 주소 사이의 거리
    private double distFromUserAddr;
}
