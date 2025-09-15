package kopo.poly.controller;


import kopo.poly.dto.CollegeDTO;
import kopo.poly.dto.MapDTO;
import kopo.poly.service.ICollegeService;
import kopo.poly.util.CmmUtil;
import kopo.poly.util.EncryptUtil;
import kopo.poly.util.GeocoderUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;


@Controller
@Slf4j
@RequestMapping("/college")
@RequiredArgsConstructor
public class CollegeController {

    private final ICollegeService collegeService;

    @ResponseBody
    @GetMapping(value = "collegeSearchPage2")
    public List<CollegeDTO> collegeSearchPage2(ModelMap modelMap, HttpSession session) throws Exception {
        log.info(getClass().getName() + "collegeSearchPage start");
        List<CollegeDTO> rList = new ArrayList<>();
        try {
            String userAddr = (String) session.getAttribute("SS_USER_ADDR1");
            log.info("userAddr : " + userAddr);

            MapDTO userMapDTO = GeocoderUtil.geocoder(EncryptUtil.decAes128CBC(userAddr));

            if (userMapDTO == null) {
                log.info("geocoder result is null");
            } else {

                //x값이 경도값(lon), y값이 위도값(lan)
                String lon = CmmUtil.nvl(userMapDTO.getX());
                String lat = CmmUtil.nvl(userMapDTO.getY());

                log.info("user's point -> lon : "+lon+" , lon : "+lat);
                //사용자의 좌표를 userMapDTO라는 key로 이름붙혀 전달
                modelMap.addAttribute("userMapDTO", userMapDTO);

                rList = collegeService.sortCollegeInfoByDistFromUserAddr(userMapDTO);

                if (rList == null) {
                    log.info("result is null");
                    rList = new ArrayList<>();
                }

            }

        } catch (Exception e) {
            log.info("error occurred");
            e.printStackTrace();
        }

        modelMap.addAttribute("rList", rList);
        log.info(getClass().getName() + "collegeSearchPage end");

        return rList;
    }

    @GetMapping(value = "collegeSearchPage")
    public String collegeSearchPage(ModelMap modelMap, HttpSession session) throws Exception {
        log.info(getClass().getName() + "collegeSearchPage start");
        List<CollegeDTO> rList = new ArrayList<>();
        try {
            String userAddr = (String) session.getAttribute("SS_USER_ADDR1");
            log.info("userAddr : " + userAddr);

            MapDTO userMapDTO = GeocoderUtil.geocoder(EncryptUtil.decAes128CBC(userAddr));

            if (userMapDTO == null) {
                log.info("geocoder result is null");
            } else {

                //x값이 경도값(lon), y값이 위도값(lan)
                String lon = CmmUtil.nvl(userMapDTO.getX());
                String lat = CmmUtil.nvl(userMapDTO.getY());

                log.info("user's point -> lon : "+lon+" , lon : "+lat);
                //사용자의 좌표를 userMapDTO라는 key로 이름붙혀 전달
                modelMap.addAttribute("userMapDTO", userMapDTO);

                rList = collegeService.sortCollegeInfoByDistFromUserAddr(userMapDTO);

                if (rList == null) {
                    log.info("result is null");
                    rList = new ArrayList<>();
                }

            }

        } catch (Exception e) {
            log.info("error occurred");
            e.printStackTrace();
        }

        modelMap.addAttribute("rList", rList);
        log.info(getClass().getName() + "collegeSearchPage end");

        return "/College/college";
    }



    @GetMapping(value = "insertCollegeInfo")
    public String insertCollegeInfo() throws Exception {

        log.info(getClass().getName() + "api test start");

        collegeService.CollegeInsert();

        log.info(getClass().getName() + "api test end");

        return "/user/userLogin";
    }

}
