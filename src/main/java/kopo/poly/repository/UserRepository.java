package kopo.poly.repository;


import kopo.poly.repository.entity.CalendarEntity;
import kopo.poly.repository.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<UserEntity, String> {

    // 아이디로 회원 존재 여부체크
    Optional<UserEntity> findById(String ID);

    //로그인
    Optional<UserEntity> findByIdAndPw(String id, String pw);

    //이메일 중복 체크
    Optional<UserEntity> findByEmail(String email);



}
