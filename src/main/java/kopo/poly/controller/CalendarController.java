package kopo.poly.controller;

import kopo.poly.dto.CalendarDTO;
import kopo.poly.dto.MsgDTO;
import kopo.poly.service.ICalendarService;
import kopo.poly.util.CmmUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/calendar")
public class CalendarController {
    private final ICalendarService calendarService;

    /*캘린더 페이지*/
    @GetMapping(value = "/main")
    public String Calendar() throws Exception {
        log.info(getClass().getName() + "Calendar Start");

        return "/main/Calendar";
    }

    /**
     * AJAX 캘린더 일기 작성
     */
    @ResponseBody
    @PostMapping("insert")
    public MsgDTO calendarInsert(HttpServletRequest request, HttpSession session) throws Exception {

        log.info(getClass().getName() + "CalendarList start");
        String msg = ""; //성공여부를 담을 변수
        MsgDTO dto = null;
        int res = 0;
        try {
//          캘린더 필요정보 담아서 dto에 담기
            CalendarDTO cDTO = new CalendarDTO();
            cDTO.setTitle(CmmUtil.nvl(request.getParameter("title")));
            cDTO.setContents(CmmUtil.nvl(request.getParameter("contents")));
            cDTO.setDate(CmmUtil.nvl(request.getParameter("date")));
            cDTO.setUserId(CmmUtil.nvl((String) session.getAttribute("SS_USER_ID"))); // 세션정보 가져오기


            log.info("캘린더 제목 : " + cDTO.getTitle());
            log.info("캘린더 내용 : " + cDTO.getContents());
            log.info("캘린더 날짜 : " + cDTO.getDate());
            log.info("등록자 아이디 : " + cDTO.getUserId());

            CalendarDTO rDTO = Optional.ofNullable(calendarService.getCalendarInfo(cDTO)).orElseGet(CalendarDTO::new);

            log.info(rDTO.getContents());

            if (rDTO.getTitle() == null) {
                calendarService.insertCalendar(cDTO); // db에 저장하기 -> 서비스
                res = 1;
            }


        } catch (Exception e) {
            msg = "실패하였습니다. : " + e.getMessage();
            log.info(e.toString());
            e.printStackTrace();
        } finally {
            dto = new MsgDTO();
            if (res == 1) {
                msg = "등록되었습니다";
            } else {
                msg = "이미 같은 날짜에 이미 등록된 일기가 있습니다 수정해주세요";
            }
            dto.setMsg(msg);
        }
        log.info(getClass().getName() + "CalendarList end");
        return dto;
    }

    @PostMapping("list")
    @ResponseBody
    public List<CalendarDTO> calendarList(HttpSession session) throws Exception {
        log.info(getClass().getName() + "calendarList start");
        List<CalendarDTO> rList = null;
        String id = CmmUtil.nvl((String) session.getAttribute("SS_USER_ID"));
        rList = Optional.ofNullable(calendarService.getCalendarList(id)).orElseGet(ArrayList::new);
        log.info("조회 list 사이즈 " + rList.size());
        log.info(getClass().getName() + "calendarList start");
        return rList;
    }


    @GetMapping(value = "info")
    @ResponseBody
    public CalendarDTO calendarInfo(HttpServletRequest request ,HttpSession session) throws Exception {
        log.info(getClass().getName() + "calendarInfo start");

        CalendarDTO cDTO = new CalendarDTO();
        cDTO.setUserId(CmmUtil.nvl((String) session.getAttribute("SS_USER_ID"))); // 세션정보 가져오기

        cDTO.setDate(CmmUtil.nvl(request.getParameter("EditDate")));

        log.info("userId : " + cDTO.getUserId());
        log.info("EditDate : " + cDTO.getDate());

        CalendarDTO rDTO = Optional.ofNullable(calendarService.getCalendarInfo(cDTO)).orElseGet(CalendarDTO::new);

        log.info(getClass().getName() + "calendarInfo end");

        return rDTO;
    }

    @PostMapping(value = "delete")
    @ResponseBody
    public MsgDTO calendarDelete(HttpServletRequest request) throws Exception {

        log.info(getClass().getName() + "calendarDelete start");

        String msg = "";
        MsgDTO dto = null;

        try {


            CalendarDTO cDTO = new CalendarDTO();

            cDTO.setCalendarSeq(Long.valueOf(CmmUtil.nvl(request.getParameter("seq"))));
            log.info(getClass().getName() + "삭제하고 싶은 seq :" + cDTO.getCalendarSeq());

            calendarService.deleteCalendar(cDTO);
            msg = "삭제되었습니다";

        } catch (Exception e) {
            msg = "실패하였습니다. : " + e.getMessage();
            log.info(e.toString());
            e.printStackTrace();
        } finally {
            dto = new MsgDTO();
            dto.setMsg(msg);
            log.info(getClass().getName() + "calendarDelete start");
        }

        return dto;
    }

    @PostMapping(value = "update")
    @ResponseBody
    public MsgDTO calendarUpdate(HttpServletRequest request, HttpSession session) throws Exception {
        log.info(getClass().getName() + "calendarUpdate start");

        String msg = "";
        MsgDTO dto = null;

        try {
            String userId = "1234";
            CalendarDTO cDTO = new CalendarDTO();
            cDTO.setUserId(CmmUtil.nvl((String) session.getAttribute("SS_USER_ID"))); // 세션정보 가져오기
            cDTO.setCalendarSeq(Long.valueOf(CmmUtil.nvl(request.getParameter("seq"))));
            cDTO.setTitle(CmmUtil.nvl(request.getParameter("editTitle")));
            cDTO.setContents(CmmUtil.nvl(request.getParameter("editContent")));
            cDTO.setDate(CmmUtil.nvl(request.getParameter("dateEdit")));

            log.info("seq 번호 : " + cDTO.getCalendarSeq());
            log.info(" 제목 : " + cDTO.getTitle());
            log.info(" 내용 : " + cDTO.getContents());
            log.info("날짜 : " + cDTO.getDate());

            calendarService.updateCalendar(cDTO);
            msg = "수정되었습니다";

        } catch (Exception e) {
            msg = "실패하였습니다. : " + e.getMessage();
            log.info(e.toString());
            e.printStackTrace();

        } finally {
            dto = new MsgDTO();
            dto.setMsg(msg);
            log.info(getClass().getName() + "calendarUpdate end");

        }

        return dto;
    }
}
