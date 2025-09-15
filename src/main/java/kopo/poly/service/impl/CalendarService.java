package kopo.poly.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import kopo.poly.dto.CalendarDTO;
import kopo.poly.repository.CalendarRepository;
import kopo.poly.repository.entity.CalendarEntity;
import kopo.poly.service.ICalendarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class CalendarService implements ICalendarService {

    private final CalendarRepository calendarRepository;

    @Override
    public void insertCalendar(CalendarDTO cDTO) {

        log.info(getClass().getName() + "insertCalendar start");

        CalendarEntity cEntity = CalendarEntity.builder()
                .title(cDTO.getTitle()).contents(cDTO.getContents()).date(cDTO.getDate())
                .userId(cDTO.getUserId()).build();


        calendarRepository.save(cEntity);

        log.info(getClass().getName() + "insertCalendar end");

    }

    @Override
    public List getCalendarList(String id) {

        log.info(getClass().getName() + "getCalendarList start");

        List<CalendarEntity> rList = calendarRepository.findAllByUserId(id);

        List<CalendarDTO> nList = new ObjectMapper().convertValue(rList, new TypeReference<List<CalendarDTO>>() {});

        log.info(getClass().getName() + "getCalendarList end");
        return nList;
    }

    @Override
    public CalendarDTO getCalendarInfo(CalendarDTO cDTO) {

        log.info(getClass().getName()+ "getCalendarInfo start");

        CalendarEntity cEntity = calendarRepository.findByDateAndUserId(cDTO.getDate(), cDTO.getUserId());
        CalendarDTO rDTO = new ObjectMapper().convertValue(cEntity, CalendarDTO.class);

        log.info(getClass().getName()+ "getCalendarInfo end");

        return rDTO;
    }

    @Override
    public void deleteCalendar(CalendarDTO cDTO) {
        log.info(getClass().getName() + "deleteCalendar start");

        calendarRepository.deleteById(cDTO.getCalendarSeq());

        log.info(getClass().getName() + "deleteCalendar end");

    }

    @Transactional
    @Override
    public void updateCalendar(CalendarDTO cDTO) {

        log.info(getClass().getName() + "updateCalendar start ");

        CalendarEntity cEntity = CalendarEntity.builder()
                .calendarSeq(cDTO.getCalendarSeq()).title(cDTO.getTitle()).contents(cDTO.getContents()).userId(cDTO.getUserId())
                .date(cDTO.getDate()).build();


        calendarRepository.save(cEntity);

        log.info(getClass().getName() + "updateCalendar end ");
    }


}
