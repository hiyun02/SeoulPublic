package kopo.poly.service;

import kopo.poly.dto.CalendarDTO;

import java.util.List;

public interface ICalendarService {
    void insertCalendar(CalendarDTO cDTO)throws Exception; // 캘린더 일정 등록 AJAX

    List getCalendarList(String id)throws Exception; // 캘린더 일정 가져오기 AJAX

    CalendarDTO getCalendarInfo(CalendarDTO cDTO); // 캘린더 일정 수정 삭제 상세보기 AJAX

    void deleteCalendar(CalendarDTO cDTO); // 캘린더 일정 삭제 AJAX

    void updateCalendar(CalendarDTO cDTO); // 캘린더 일정 수정 AJAX
}
