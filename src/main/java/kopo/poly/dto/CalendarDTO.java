package kopo.poly.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CalendarDTO {

    private Long calendarSeq;//해당 테이블 pk
    private String title; // 제목
    private String contents;// 내용
    private String date;//날짜
    private String userId;// 등록자 정보
}
