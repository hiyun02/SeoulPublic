package kopo.poly.controller;


import kopo.poly.dto.MailCodeDTO;
import kopo.poly.dto.MsgDTO;
import kopo.poly.dto.UserDTO;
import kopo.poly.service.IMailService;
import kopo.poly.service.IUserService;
import kopo.poly.util.CmmUtil;
import kopo.poly.util.EncryptUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;


@Controller
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final IUserService userService;
    private final IMailService mailService;

    /**
     * 회원가입 창 보여주기
     */
    @GetMapping(value = "/userRegForm")
    public String userRegForm() throws Exception {
        log.info(getClass().getName() + "userRegForm start");
        log.info(getClass().getName() + "userRegForm end");
        return "/user/userRegform";
    }


    /**
     * 회원가입 로직 처리
     */

    @PostMapping(value = "userInsert")
    public String insertUser(HttpServletRequest request, ModelMap model) throws Exception {

        log.info(getClass().getName() + " insertUser start");

        // 결과를 사용자에게 반환
        String msg = "";
        String url = "";

        try {
            // 페이지에서 request 받아서 DTO에 넣기
            UserDTO pDTO = new UserDTO();

            pDTO.setId(CmmUtil.nvl(request.getParameter("id"))); // id
            pDTO.setNickName(CmmUtil.nvl(request.getParameter("nickname"))); // 닉네임
            pDTO.setName(CmmUtil.nvl(request.getParameter("name"))); //이름

            pDTO.setPw(EncryptUtil.encHashSHA256(CmmUtil.nvl(request.getParameter("pw")))); // 비밀번호 (복호화가 불가능한 해쉬 알고리즘 적용)

            pDTO.setEmail(EncryptUtil.encAES128CBC(CmmUtil.nvl(request.getParameter("email")))); // 이메일 (복호화 가능한 알고리즘 적용)
            pDTO.setAddr1(EncryptUtil.encAES128CBC(CmmUtil.nvl(request.getParameter("addr1")))); // 주소 (복호화 가능한 알고리즘 적용)
            pDTO.setAddr2(EncryptUtil.encAES128CBC(CmmUtil.nvl(request.getParameter("addr2")))); // 상세주소 (복호화 가능한 알고리즘 적용)


            log.info("dto에 담긴 id : " + pDTO.getId());
            log.info("dto에 담긴 닉네임 :" + pDTO.getNickName());
            log.info("dto에 담긴 이름 :" + pDTO.getName());
            log.info("dto에 담긴 암호화된 비밀번호 :" + pDTO.getPw());
            log.info("dto에 담긴 암호화된 이메일 :" + pDTO.getEmail());
            log.info("dto에 담긴 암호화된 기본주소 :" + pDTO.getAddr1());
            log.info("dto에 담긴 암호화된 상세주소 :" + pDTO.getAddr2());


            int res = userService.insertUser(pDTO);

            log.info("회원가입 결과 : " + res);

            if (res == 1) {
                msg = "회원가입 완료";
                url = "/user/login";

            } else if (res == 2) {
                msg = "이미 가입된 이메일 주소";
                url = "/user/userRegForm";
            } else {
                msg = " 오류로 인해 회원가입이 실패하였습니다 다시 시도해주세요";
                url = "/user/userRegForm";
            }


        } catch (Exception e) {

            msg = "실패하였습니다" + e;
            log.info(e.toString());
            e.printStackTrace(); //예외가 발생한 원인을 추적하기 위해 사용
        } finally {
            log.info(getClass().getName() + " insertUser end");

            model.addAttribute("msg", msg);
            model.addAttribute("url", url);
        }


        return "/redirect";
    }


    /**
     * 로그인 창 보여주기
     */
    @GetMapping(value = "/login")
    public String login() throws Exception {
        log.info(getClass().getName() + "login start");
        log.info(getClass().getName() + "login end");
        return "/user/userLogin";
    }

    /**
     * 로그인 처리
     */
    @PostMapping(value = "getUserLoginCheck")
    public String getUserLoginCheck(HttpServletRequest request, ModelMap model, HttpSession session) throws Exception {

        log.info(getClass().getName() + "getUserLoginCheck start ");

        String msg = "";
        String url = "";

        int res = 0;

        try {

            UserDTO pDTO = new UserDTO();

            String id = CmmUtil.nvl(request.getParameter("id"));
            String pw = EncryptUtil.encHashSHA256(CmmUtil.nvl(request.getParameter("pw")));

            log.info("로그인 id " + id);
            log.info("로그인 pw " + pw);

            pDTO.setId(id);
            pDTO.setPw(pw);

            pDTO = userService.getUserLoginCheck(pDTO);

            if (pDTO != null) {

                url = "/calendar/main";
                msg = "로그인 성공!";

                session.setAttribute("SS_USER_ID", pDTO.getId());
                session.setAttribute("SS_USER_EMAIL", pDTO.getEmail());
                session.setAttribute("SS_USER_NAME", pDTO.getName());
                session.setAttribute("SS_USER_NICKNAME", pDTO.getNickName());
                session.setAttribute("SS_USER_ADDR1", pDTO.getAddr1());
                session.setAttribute("SS_USER_ADDR2", pDTO.getAddr2());
                session.setAttribute("SS_USER_DELYN", pDTO.getDelYn());

            } else {
                url = "/user/login";
                msg = "로그인 실패! 다시한번 더 확인해주세요";
            }

        } catch (Exception e) {

            log.info(e.toString());
            msg = "실패하였습니다 다시 시도해주세요";
            e.printStackTrace(); //예외가 발생한 원인을 추적하기 위해 사용


        } finally {


            model.addAttribute("msg", msg);
            model.addAttribute("url", url);

            log.info(getClass().getName() + "getUserLoginCheck end ");
        }

        return "/redirect";
    }

    /**
     * 아이디 중복확인
     */
    @ResponseBody
    @PostMapping(value = "userIdCheck")
    public Map<String, Integer> idCheck(HttpServletRequest request) throws Exception {

        log.info(getClass().getName() + "idCheck start ");

        Map<String, Integer> map = new HashMap<>();

        String id = CmmUtil.nvl(request.getParameter("id"));

        // 중복값이 있으면0, 없으면 1
        int res = userService.idCheck(id);

        map.put("code", res);

        log.info(getClass().getName() + "idCheck End ");

        return map;
    }

    /**
     * 회원가입시 이메일 인증
     */
    @ResponseBody
    @PostMapping(value = "sendCode")
    public Map<String, Integer> sendCode(HttpServletRequest request, HttpSession session) throws Exception {
        log.info(getClass().getName() + "sendCode start");

        Map<String, Integer> map = new HashMap<>();

        MailCodeDTO mDTO = new MailCodeDTO();

        mDTO.setToMail(CmmUtil.nvl(request.getParameter("email")));
        mDTO.setMailCode(CmmUtil.nvl(request.getParameter("mailCode")));

        session.getAttribute(mDTO.getMailCode());

        log.info(" user id : " + mDTO.getToMail());
        log.info("mailCode : " + mDTO.getMailCode());

        int res = mailService.sendCode(mDTO);

        if (res == 1) {
            log.info(this.getClass().getName() + " 이미 가입된 이메일");
        } else if (res == 2) {
            log.info(this.getClass().getName() + " 인증코드가 전송! ");
        } else {
            log.info(this.getClass().getName() + " 인증코드 전송을 실패");
        }

        map.put("code", res);

        log.info(getClass().getName() + "sendCode end");

        return map;
    }

    /**
     * 비밀번호 찾기
     */
    @GetMapping(value = "findPw")
    public String findPw() throws Exception {
        log.info(getClass().getName() + "findPw start");
        log.info(getClass().getName() + "findPw end");
        return "/user/findPw";
    }

    /**
     * 이메일 일치 확인 후에 임시 비밀번호 전송
     */
    @PostMapping("findPw_st")
    public String pwCode(HttpServletRequest request, ModelMap model) throws Exception {

        log.info(getClass().getName() + "pwCode start");

        UserDTO uDTO = new UserDTO();
        uDTO.setId(CmmUtil.nvl(request.getParameter("id")));
        uDTO.setEmail(CmmUtil.nvl(request.getParameter("email")));

        log.info("DTO에 담긴 아이디 : " + uDTO.getId());
        log.info("DTO에 담긴 이메일 : " + uDTO.getEmail());

        String msg = "";
        String url = "";

        int res = mailService.pwCode(uDTO);

        if (res == 1) {
            msg = "가입하신 메일로 임시 비밀번호를 전송하였습니다";
            url = "/user/login";
        } else {
            msg = "이메일이 등록되어 있지 않습니다 다시 한번 확인해주세요";
            url = "/user/findPw";
        }

        model.addAttribute("msg", msg);
        model.addAttribute("url", url);

        log.info(getClass().getName() + "pwCode end");


        return "redirect";

    }

    @GetMapping(value = "logout")
    public String logout(HttpServletRequest request) throws Exception {
        log.info(getClass().getName() + "logout start");


        try {
            HttpSession session = request.getSession(false);
            // session이 null이 아니라는건 기존에 세션이 존재했었다는 뜻이므로
            // 세션이 null이 아니라면 session.invalidate()로 세션 삭제해주기.
            if (session != null) {
                session.invalidate();
            }
        } catch (Exception e) {

            log.info(e.toString());
            e.printStackTrace(); //예외가 발생한 원인을 추적하기 위해 사용

        }
        log.info(getClass().getName() + "logout end");
        return "/user/userLogin";
    }

    /**
     * 마이페이지 보여주기
     * @param session
     * @param model
     * @return
     * @throws Exception
     */
    @GetMapping(value = "myPage")
    public String myPage(HttpSession session, ModelMap model) throws Exception {

        log.info(getClass().getName() + "myPage start");
        String id = CmmUtil.nvl((String) session.getAttribute("SS_USER_ID")); // 세션정보 가져오기

        log.info("세션을 가져온 id 값 : " + id);

        UserDTO uDTO = userService.getUserMyPage(id);


        uDTO.setEmail(EncryptUtil.decAes128CBC(uDTO.getEmail()));
        uDTO.setPw("");
        uDTO.setAddr1(EncryptUtil.decAes128CBC(uDTO.getAddr1()));
        uDTO.setAddr2(EncryptUtil.decAes128CBC(uDTO.getAddr2()));

        model.addAttribute(uDTO);

        log.info("가져온 정보 사용자이름 " + uDTO.getName());
        log.info(getClass().getName() + "myPage end");
        return "/user/myPage";
    }

    @PostMapping(value = "myPage_St")
    public String myPage_St(HttpServletRequest request, ModelMap model, HttpSession session)throws Exception {
        // 결과를 사용자에게 반환
        String msg = "";
        String url = "";

        try {
            // 페이지에서 request 받아서 DTO에 넣기
            UserDTO pDTO = new UserDTO();

            pDTO.setId(CmmUtil.nvl((String) session.getAttribute("SS_USER_ID"))); // 세션정보 가져오기
            pDTO.setNickName(CmmUtil.nvl(request.getParameter("nickname"))); // 닉네임
            pDTO.setName(CmmUtil.nvl(request.getParameter("name"))); //이름

            pDTO.setEmail(EncryptUtil.encAES128CBC(CmmUtil.nvl(request.getParameter("email")))); // 이메일 (복호화 가능한 알고리즘 적용)
            pDTO.setAddr1(EncryptUtil.encAES128CBC(CmmUtil.nvl(request.getParameter("addr1")))); // 주소 (복호화 가능한 알고리즘 적용)
            pDTO.setAddr2(EncryptUtil.encAES128CBC(CmmUtil.nvl(request.getParameter("addr2")))); // 상세주소 (복호화 가능한 알고리즘 적용)

            log.info("dto에 담긴 id : " + pDTO.getId());
            log.info("dto에 담긴 닉네임 :" + pDTO.getNickName());
            log.info("dto에 담긴 이름 :" + pDTO.getName());
            log.info("dto에 담긴 암호화된 이메일 :" + pDTO.getEmail());
            log.info("dto에 담긴 암호화된 기본주소 :" + pDTO.getAddr1());
            log.info("dto에 담긴 암호화된 상세주소 :" + pDTO.getAddr2());

            userService.updateUser(pDTO);

            msg = "수정되었습니다";
            url = "/calendar/main";

        } catch (Exception e) {

            msg = "실패하였습니다" + e;
            log.info(e.toString());
            e.printStackTrace(); //예외가 발생한 원인을 추적하기 위해 사용
        } finally {
            log.info(getClass().getName() + " insertUser end");

            model.addAttribute("msg", msg);
            model.addAttribute("url", url);
        }
        return "/redirect";
    }

    @GetMapping(value = "withdraw")
    public String withdraw(HttpSession session, ModelMap model)throws Exception {
        log.info(getClass().getName() + "withdraw  start");
        String msg = "";
        String url = "";

        try {
            String id = CmmUtil.nvl((String) session.getAttribute("SS_USER_ID"));


            userService.deleteUser(id);

            msg = "계정이 탈퇴되었습니다";
            url = "/user/login";

        } catch (Exception e) {

            msg = "실패하였습니다" + e;
            log.info(e.toString());
            e.printStackTrace(); //예외가 발생한 원인을 추적하기 위해 사용
        }finally {
            log.info(getClass().getName() + "withdraw  end");

            model.addAttribute("msg", msg);
            model.addAttribute("url", url);
        }
        return "/redirect";

    }



}
