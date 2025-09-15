package kopo.poly.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {

    // 유저정보 dto

    private String email;//이메일

    private String id;// 아이디

    private String pw;//비밀번호
    private String name;//이름

    private String nickName;// 닉네임

    private String addr1;//주소
    private String addr2;//상세주소

    private String delYn;//회원탈퇴여부

}
