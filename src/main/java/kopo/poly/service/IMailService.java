package kopo.poly.service;

import kopo.poly.dto.MailCodeDTO;
import kopo.poly.dto.UserDTO;

public interface IMailService {
    /**
        회원가입시 메일 인증 보내기
     */
    int sendCode(MailCodeDTO mDTO) throws Exception;

    /**
     * @param uDTO 이메일 아아디가 담긴 dto
     * @return 성공여부 (성공하면 1 , 실패시 0)
     */
    int pwCode(UserDTO uDTO) throws Exception;
}