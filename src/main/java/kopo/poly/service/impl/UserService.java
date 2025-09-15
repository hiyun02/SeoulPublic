package kopo.poly.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import kopo.poly.dto.CalendarDTO;
import kopo.poly.dto.UserDTO;
import kopo.poly.repository.CalendarRepository;
import kopo.poly.repository.UserRepository;
import kopo.poly.repository.entity.NoticeEntity;
import kopo.poly.repository.entity.UserEntity;
import kopo.poly.service.IUserService;
import kopo.poly.util.CmmUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.User;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.Optional;


@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements IUserService {

    private final UserRepository userRepository;
    private final CalendarRepository calendarRepository;

    /*
        회원가입
        회원가입 성공 ㅣ 1, 아이디 중복으로인한 가입취소 : 2, 기타에러 : 0
     */
    @Override
    public int insertUser(UserDTO pDTO) throws Exception {
        log.info(this.getClass().getName() + "insertUser start ");

        int res = 0;

        String ID = pDTO.getId();

        //회원가입 중복 방지를 위해 DB 조회
        Optional<UserEntity> rEntity = userRepository.findById(ID);


        if (rEntity.isPresent()) {
            //동일한 ID가 존재하면 RES =2
            res = 2;
        } else {
            //Entity 생성 및 값 등록
            UserEntity pEntity = UserEntity.builder()
                    .email(pDTO.getEmail()).id(pDTO.getId()).pw(pDTO.getPw())
                    .name(pDTO.getName()).nickName(pDTO.getNickName())
                    .addr1(pDTO.getAddr1()).addr2(pDTO.getAddr2())
                    .build();

            //회원정보 DB 저장
            userRepository.save(pEntity);

            //회원가입 후 저장이 안되었을 수도 있으니 한번 더 조회
            rEntity = userRepository.findById(ID);

            if (rEntity.isPresent()) {
                //정상적으로 값이 존재하면 RES =1
                res = 1;

            } else { //값이 없음
                res = 0;
            }


        }


        log.info(this.getClass().getName() + "insertUser End ");

        return res;
    }

    @Override
    public UserDTO getUserLoginCheck(UserDTO pDTO) throws Exception {

        log.info(getClass().getName() + "getUserLoginCheck start");

        UserDTO userDTO = null;
        String loginId = pDTO.getId();
        String loginPw = pDTO.getPw();

        log.info("로그인 id " + loginId);
        log.info("로그인 pw " + loginPw);

        Optional<UserEntity> rEntity = userRepository.findByIdAndPw(loginId, loginPw);

        if (rEntity.isPresent()) {
            log.info("로그인 DB 조회 완료");
            UserEntity userEntity = rEntity.get();

            String id = CmmUtil.nvl(userEntity.getId());
            String email = CmmUtil.nvl(userEntity.getEmail());
            String name = CmmUtil.nvl(userEntity.getName());
            String nickName = CmmUtil.nvl(userEntity.getNickName());
            String addr1 = CmmUtil.nvl(userEntity.getAddr1());
            String addr2 = CmmUtil.nvl(userEntity.getAddr2());
            String delYn = CmmUtil.nvl(userEntity.getDelYn());

            log.info("id : " + id);
            log.info("email : " + email);
            log.info("name : " + name);
            log.info("nickName : " + nickName);
            log.info("addr1 : " + addr1);
            log.info("addr2 : " + addr2);
            log.info("delYn : " + delYn);

            userDTO = new UserDTO();
            userDTO.setId(id);
            userDTO.setEmail(email);
            userDTO.setName(name);
            userDTO.setNickName(nickName);
            userDTO.setAddr1(addr1);
            userDTO.setAddr2(addr2);
            userDTO.setDelYn(delYn);

        } else {
            log.info("로그인 실패");
        }

        log.info(getClass().getName() + "getUserLoginCheck end");

        return userDTO;
    }

    @Override
    public int idCheck(String id) throws Exception {

        log.info(getClass().getName() + "idCheck Start ");

        int res = 0;

        Optional<UserEntity> rEntity = userRepository.findById(id);

        if (rEntity.isPresent()) res = 1;


        log.info(getClass().getName() + "idCheck end ");

        return res;
    }

    @Override
    public UserDTO getUserMyPage(String id) throws Exception {

        log.info(getClass().getName() + "getUserMyPage start");

        Optional<UserEntity> rEntity = userRepository.findById(id);
        UserDTO uDTO = new ObjectMapper().convertValue(rEntity.get(), UserDTO.class);
        log.info(getClass().getName() + "getUserMyPage end");

        return uDTO;
    }

    @Override
    public void updateUser(UserDTO pDTO) {
        log.info(this.getClass().getName() + "insertUser start ");


        Optional<UserEntity> rEntity = userRepository.findById(pDTO.getId());
        UserDTO uDTO = new ObjectMapper().convertValue(rEntity.get(), UserDTO.class);

        log.info("uDTO의 PW의 값 : " + uDTO.getPw());


        //Entity 생성 및 값 등록
        UserEntity pEntity = UserEntity.builder()
                .id(pDTO.getId()).pw(uDTO.getPw()).email(pDTO.getEmail())
                .name(pDTO.getName()).nickName(pDTO.getNickName())
                .addr1(pDTO.getAddr1()).addr2(pDTO.getAddr2())
                .build();

        //회원정보 DB 저장
        userRepository.save(pEntity);

        log.info(this.getClass().getName() + "insertUser End ");

    }

    @Override
    @Transactional
    public void deleteUser(String id) throws Exception {
        log.info(getClass().getName() + "deleteUser start ");


        userRepository.deleteById(id); // 회원정보 삭제

        calendarRepository.deleteByUserId(id); // 캘린더 내용 삭제

        log.info(getClass().getName() + "deleteUser end ");
    }


}
