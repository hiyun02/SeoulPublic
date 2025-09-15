package kopo.poly.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MailCodeDTO {

    private String toMail;// 받는 사람
    private String mailCode; // 메일로 전송될 코드
}
