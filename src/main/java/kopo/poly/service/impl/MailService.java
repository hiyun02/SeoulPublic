package kopo.poly.service.impl;

import kopo.poly.dto.MailCodeDTO;
import kopo.poly.dto.UserDTO;
import kopo.poly.repository.UserRepository;
import kopo.poly.repository.entity.UserEntity;
import kopo.poly.service.IMailService;
import kopo.poly.util.CmmUtil;
import kopo.poly.util.EncryptUtil;
import kopo.poly.util.MailCodeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;

import javax.mail.internet.MimeMessage;
import javax.swing.text.html.parser.Entity;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Service
public class MailService implements IMailService {


    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromMail;


    private final UserRepository userRepository;

    /**
     * 인증 메일 보내주기
     */

    @Override
    public int sendCode(MailCodeDTO mDTO) throws Exception {

        log.info(getClass().getName() + "sendCode start");

        int res = 0;


        String email = EncryptUtil.encAES128CBC(CmmUtil.nvl(mDTO.getToMail()));

        Optional<UserEntity> rEntity = userRepository.findByEmail(email);

        if (rEntity.isPresent()) {
            res = 1;// 이메일 중복
        } else {


            try {

                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper messageHelper = new MimeMessageHelper(message, "UTF-8");

                message.setSubject("WZIP의 인증 메일번호가 도착했습니다"); //제목
                String msgg = "";
                msgg += "<div style = 'margin:100px;' >";
                msgg += "<h1> 안녕하세요 WZIP 입니다 ! </h1> ";
                msgg += "<br>";
                msgg += "<p> 회원가입 창으로 돌아가 아래 코드를 입력해주세요 </p>";
                msgg += "<br>";
                msgg += "<p> 감사합니다 </p>";
                msgg += "<br>";
                msgg += "<h3 style='color:blue;'> 회원가입 코드입니다. </h3>";
                msgg += "<div style='font-size:130%'>";
                msgg += "CODE : <strong>";
                msgg += mDTO.getMailCode() + "</strong> <br> <div><br>";


                message.setText(msgg, "utf-8", "html"); // 정보, 인코딩방식, 타입 저장
                message.setFrom(fromMail);

                messageHelper.setTo(mDTO.getToMail()); //받는사람
                messageHelper.setFrom(fromMail); //보내는 사람

                mailSender.send(message);

                res = 2;

            } catch (Exception e) {
                log.info("[ERR0R] " + this.getClass().getName() + " doSendMail : " + e);

            }

        }
        log.info(getClass().getName() + "sendCode end");

        return res;

        }

    /**
     * 이메일 일치 후 임시 비밀번호 발급
     */
    @Override
    public int pwCode(UserDTO uDTO) throws Exception {
        log.info(getClass().getName() + "pwCode start ");

        String id = CmmUtil.nvl(uDTO.getId());
        String email = CmmUtil.nvl(uDTO.getEmail());
        String newPwd = CmmUtil.nvl(MailCodeUtil.createKey());

        int res = 0;

        try {
            Optional<UserEntity> rEntity = userRepository.findById(id);
            UserEntity kEntity = rEntity.get();

            if (rEntity.isPresent()) {
                res = 1;


                UserEntity pEntity = UserEntity.builder()
                        .email(kEntity.getEmail()).name(kEntity.getName())
                        .nickName(kEntity.getNickName()).addr1(kEntity.getAddr1())
                        .addr2(kEntity.getAddr2())
                        .id(id).pw(EncryptUtil.encHashSHA256(newPwd)).build();

                userRepository.save(pEntity);
                log.info("임시비밀번호로 업데이트 성공");

                //ㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡㅡ

                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper messageHelper = new MimeMessageHelper(message, "UTF-8");
                message.setSubject("WZIP 로부터 임시 비밀번호가 도착했습니다. "); // 제목
                String msgg = "";
                msgg += "<div style = 'margin:100px;' >";
                msgg += "<h1> 안녕하세요 WZIP 입니다 ! </h1> ";
                msgg += "<br>";
                msgg += "<p> 아래 임시비밀번호를 확인하시고 로그인을 시도해주세요. </p>";
                msgg += "<br>";
                msgg += "<p> 로그인 후 반드시 회원수정을 통해 비밀번호를 변경해주세요! </p>";
                msgg += "<p> 감사합니다 </p>";
                msgg += "<br>";
                // msgg+= "<div align='center' style='border:1px solid black; font-family:verdana';>";
                msgg += "<h3 style='color:blue;'> 회원님의 임시비밀번호 입니다. </h3>";
                msgg += "<div style='font-size:130%'>";
                msgg += "임시비밀번호 : <strong>";
                msgg += newPwd + "</strong> <br> <div><br>";
                // msgg+= "</div>";

                message.setText(msgg, "utf-8", "html");
                message.setFrom(fromMail);

                messageHelper.setTo(email);
                messageHelper.setFrom(fromMail);

                mailSender.send(message);

            }else {
                log.info("업데이트 실패");
                }

        }catch (Exception e) {
            res = 0;
            log.info("[ERR0R] " + this.getClass().getName() + " doSendMail : " + e);

        }
        log.info(getClass().getName() + "pwCode end ");

        return res;
    }

}
