package kopo.poly.service;


import kopo.poly.dto.UserDTO;

public interface IUserService {

    /**
      회원가입
      회원가입 성공 ㅣ 1, 아이디 중복으로인한 가입취소 : 2, 기타에러 : 0
   */
    int insertUser(UserDTO pDTO)throws Exception;

    /**
     *
     * @param pDTO ID 비밀번호 정보
     * @return 로그인 성공 여부 ( res = 1 성공, res =0 실패)
     * @throws Exception
     */
    UserDTO getUserLoginCheck(UserDTO pDTO)throws Exception;

    /**
     *
     * @param id
     * @return 중복 없으면 1, 있으면 0
     * @throws Exception
     */
    int idCheck(String id) throws Exception;


    /**
     *
     * @param id
     * @return 유저정보
     */
    UserDTO getUserMyPage(String id)throws Exception;

    /**
     * 회원정보 수정
     * @param pDTO
     * @return
     */
    void updateUser(UserDTO pDTO);

    void deleteUser(String id)throws Exception;
}


