package kopo.poly.repository;

import kopo.poly.repository.entity.CalendarEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalendarRepository extends JpaRepository<CalendarEntity,Long> {

    List<CalendarEntity> findAllByUserId(String userId); // userId로 일치하는 항목 전체 조회

    CalendarEntity findByDateAndUserId(String date, String userId);

    void deleteByUserId(String id);



}
