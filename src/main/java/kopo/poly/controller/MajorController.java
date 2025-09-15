package kopo.poly.controller;

import kopo.poly.dto.MajorDTO.MajorDetailDTO;
import kopo.poly.dto.MajorDTO.MajorListDTO;
import kopo.poly.dto.MajorDTO.MajorRequestDTO;
import kopo.poly.service.IMajorService;
import kopo.poly.util.CmmUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RequestMapping("/major")
@RequiredArgsConstructor
@Controller
public class MajorController {
    private final IMajorService majorService;
    /*
      학과 리스트 검색
       */
    @GetMapping(value = "departmentSearch")
    public String departmentSearch() throws Exception {
        log.info(this.getClass().getName() + ".departmentSearch start");
        return "/major/departmentSearch";
    }

    @PostMapping(value = "getMajorInfoList")
    @ResponseBody
    public List<MajorListDTO> getMajorInfoList(HttpServletRequest request, ModelMap model) throws Exception {

        log.info(getClass().getName() + ".getMajorInfoList start!");

        String univSe = CmmUtil.nvl(request.getParameter("univSe"));
        String subject = CmmUtil.nvl(request.getParameter("subject"));
        String thisPage = CmmUtil.nvl(request.getParameter("thisPage"));
        String perPage = CmmUtil.nvl(request.getParameter("perPage"));
        String searchTitle = URLEncoder.encode(CmmUtil.nvl(request.getParameter("searchTitle")), "UTF-8");

        log.info("univSe : " + univSe);
        log.info("subject : " + subject);
        log.info("thisPage : " + thisPage);
        log.info("perPage : " + perPage);
        log.info("searchTitle : " + searchTitle);

        MajorRequestDTO pDTO = new MajorRequestDTO();
        pDTO.setUnivSe(univSe);
        pDTO.setSubject(subject);
        pDTO.setThisPage(thisPage);
        pDTO.setPerPage(perPage);
        pDTO.setSearchTitle(searchTitle);

        List<MajorListDTO> rList = majorService.getMajorInfoList(pDTO);
        if (rList == null) {
            rList = new ArrayList<>();
        }

        log.info("MajorList's size : "+rList.size());
        log.info(getClass().getName() + ".getMajorInfoList end!");

        return rList;
    }

    //브라우저로 요청 테스트를 진행하기 위해 Get 메서드 활용. 페이지 추가 후 post 변경 필요
    @GetMapping(value = "getMajorInfoDetail")
    public String getMajorInfoDetail(HttpServletRequest request, ModelMap model) throws Exception {

        log.info(getClass().getName() + ".getMajorInfoDetail start!");

        String univSe = CmmUtil.nvl(request.getParameter("univSe"));
        String subject = CmmUtil.nvl(request.getParameter("subject"));
        String searchTitle = URLEncoder.encode(CmmUtil.nvl(request.getParameter("searchTitle")), "UTF-8");
        String majorSeq = CmmUtil.nvl(request.getParameter("majorSeq"));
        log.info("univSe : " + univSe);
        log.info("subject : " + subject);
        log.info("searchTitle : " + searchTitle);
        log.info("majorSeq : " + majorSeq);

        MajorRequestDTO pDTO = new MajorRequestDTO();
        pDTO.setUnivSe(univSe);
        pDTO.setSubject(subject);
        pDTO.setSearchTitle(searchTitle);
        pDTO.setMajorSeq(majorSeq);

        MajorDetailDTO majorDetailDTO = majorService.getMajorInfoDetail(pDTO);
        if (majorDetailDTO == null) {
            majorDetailDTO = new MajorDetailDTO();
        }

        model.addAttribute("majorDetailDTO",majorDetailDTO);

        log.info(getClass().getName() + ".getMajorInfoDetail end!");

        return "/major/department";

    }
}
