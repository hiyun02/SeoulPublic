package kopo.poly.service.impl;

import kopo.poly.dto.MajorDTO.MajorDetailElement.*;
import kopo.poly.dto.MajorDTO.MajorListDTO;
import kopo.poly.dto.MajorDTO.MajorRequestDTO;
import kopo.poly.dto.MajorDTO.MajorDetailDTO;
import kopo.poly.service.IMajorService;
import kopo.poly.util.CmmUtil;
import lombok.extern.slf4j.Slf4j;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class MajorService implements IMajorService {

    private final String careerNetHost =
            "https://www.career.go.kr/cnet/openapi/getOpenApi?apiKey=983cbf6c855cc248e8412326f9e7773d&svcType=api&contentType=json&gubun=univ_list";

    @Override
    public List<MajorListDTO> getMajorInfoList(MajorRequestDTO pDTO) throws Exception {
        log.info(this.getClass().getName() + ".getMajorInfoList Start!");

        List<MajorListDTO> rList = null;

        try {

            StringBuilder urlBuilder = new StringBuilder();
            urlBuilder.append(careerNetHost);
            urlBuilder.append("&svcCode=MAJOR");
            urlBuilder.append("&univSe=");
            urlBuilder.append(pDTO.getUnivSe());
            urlBuilder.append("&subject=");
            urlBuilder.append(pDTO.getSubject());
            urlBuilder.append("&thisPage=");
            urlBuilder.append(pDTO.getThisPage());
            urlBuilder.append("&perPage=");
            urlBuilder.append(pDTO.getPerPage());
            urlBuilder.append("&searchTitle=");
            urlBuilder.append(pDTO.getSearchTitle());

            String requestURL = urlBuilder.toString();
            URL urlObj = new URL(requestURL);

            log.info(urlObj.toString());
            HttpURLConnection con = (HttpURLConnection) urlObj.openConnection();

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), Charset.forName("UTF-8")));

            String inputLine;
            StringBuffer response = new StringBuffer();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }

            String jsonStr = response.toString();
            System.out.println("jsonStr : " + jsonStr);

            JSONParser parser = new JSONParser();
            JSONObject jsonObj = (JSONObject) parser.parse(jsonStr);
            JSONObject dataSearch = (JSONObject) jsonObj.get("dataSearch");
            JSONArray content = (JSONArray) dataSearch.get("content");

            rList = new ArrayList<>();

            for (Object contentElementObject : content) {

                JSONObject contentElement = (JSONObject) contentElementObject;
                String totalCount = CmmUtil.nvl((String) contentElement.get("totalCount"));
                String majorSeq = CmmUtil.nvl((String) contentElement.get("majorSeq"));
                String lClass = CmmUtil.nvl((String) contentElement.get("lClass"));
                String mClass = CmmUtil.nvl((String) contentElement.get("mClass"));
                String facilName = CmmUtil.nvl((String) contentElement.get("facilName"));

                log.info("totalCount : " + totalCount);
                log.info("majorSeq : " + majorSeq);
                log.info("lClass : " + lClass);
                log.info("mClass : " + mClass);
                log.info("facilName : " + facilName);

                MajorListDTO majorListDTO = new MajorListDTO();
                majorListDTO.setTotalCount(totalCount);
                majorListDTO.setMajorSeq(majorSeq);
                majorListDTO.setLClass(lClass);
                majorListDTO.setMClass(mClass);
                majorListDTO.setFacilName(facilName);

                rList.add(majorListDTO);
            }

        } catch (Exception e) {
            log.info("error occurred");
            e.printStackTrace();
        }


        log.info(this.getClass().getName() + ".getMajorInfoList End!");

        return rList;
    }

    @Override
    public MajorDetailDTO getMajorInfoDetail(MajorRequestDTO pDTO) throws Exception {
        log.info(this.getClass().getName() + ".getMajorInfoDetail Start!");

        MajorDetailDTO majorDetailDTO = new MajorDetailDTO();
        try {
            StringBuilder urlBuilder = new StringBuilder();

            urlBuilder.append(careerNetHost);
            urlBuilder.append("&svcCode=MAJOR_VIEW");
            urlBuilder.append("&univSe=");
            urlBuilder.append(pDTO.getUnivSe());
            urlBuilder.append("&subject=");
            urlBuilder.append(pDTO.getSubject());
            urlBuilder.append("&thisPage=");
            urlBuilder.append(pDTO.getThisPage());
            urlBuilder.append("&perPage=");
            urlBuilder.append(pDTO.getPerPage());
            urlBuilder.append("&searchTitle=");
            urlBuilder.append(pDTO.getSearchTitle());
            urlBuilder.append("&majorSeq=");
            urlBuilder.append(pDTO.getMajorSeq());

            String requestURL = urlBuilder.toString();
            URL urlObj = new URL(requestURL);

            log.info(urlObj.toString());
            HttpURLConnection con = (HttpURLConnection) urlObj.openConnection();

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), Charset.forName("UTF-8")));

            String inputLine;
            StringBuffer response = new StringBuffer();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }

            String jsonStr = response.toString();
            System.out.println("jsonStr : " + jsonStr);

            JSONParser parser = new JSONParser();
            JSONObject jsonObj = (JSONObject) parser.parse(jsonStr);
            JSONObject dataSearch = (JSONObject) jsonObj.get("dataSearch");
            JSONArray content = (JSONArray) dataSearch.get("content");
            JSONObject contentElement = (JSONObject) content.get(0);

            String major = CmmUtil.nvl((String) contentElement.get("major"));
            String salary = CmmUtil.nvl((String) contentElement.get("salary"));
            String employment = CmmUtil.nvl((String) contentElement.get("employment"));
            String department = CmmUtil.nvl((String) contentElement.get("department"));
            String summary = CmmUtil.nvl((String) contentElement.get("summary"));
            log.info("major : " + major);
            log.info("salary : " + salary);
            log.info("employment : " + employment);
            log.info("department : " + department);
            log.info("summary : " + summary);
            majorDetailDTO.setMajor(major);
            majorDetailDTO.setSalary(salary);
            majorDetailDTO.setEmployment(employment);
            majorDetailDTO.setDepartment(department);
            majorDetailDTO.setSummary(summary);

            JSONArray relateSubject = (JSONArray) contentElement.get("relate_subject");
            if (relateSubject == null) relateSubject = new JSONArray();
            log.info("relateSubject : " + relateSubject);

            List<RelateSubjectDTO> relateSubjectDTOList = new ArrayList<>();
            for (Object relateSubjectElementObject : relateSubject) {
                JSONObject relateSubjectElement = (JSONObject) relateSubjectElementObject;

                String subjectDescription = CmmUtil.nvl((String)relateSubjectElement.get("subject_description"));
                String subjectName = CmmUtil.nvl((String)relateSubjectElement.get("subject_name"));
                if (subjectDescription.length() == 0) break;
                log.info("subjectDescription : " + subjectDescription);
                log.info("subjectName : " + subjectName);
                RelateSubjectDTO relateSubjectDTO = new RelateSubjectDTO();
                relateSubjectDTO.setSubjectDescription(subjectDescription);
                relateSubjectDTO.setSubjectName(subjectName);

                relateSubjectDTOList.add(relateSubjectDTO);
            }
            majorDetailDTO.setRelateSubject(relateSubjectDTOList);

            JSONArray careerAct = (JSONArray) contentElement.get("career_act");
            if (careerAct == null) careerAct = new JSONArray();
            log.info("careerAct : " + careerAct);

            List<CareerActDTO> careerActDTOList = new ArrayList<>();
            for (Object careerActElementObject : careerAct) {
                JSONObject careerActElement = (JSONObject) careerActElementObject;

                String actName = CmmUtil.nvl((String)careerActElement.get("act_name"));
                String actDescription = CmmUtil.nvl((String)careerActElement.get("act_description"));
                log.info("actName : " + actName);
                log.info("actDescription : " + actDescription);
                CareerActDTO careerActDTO = new CareerActDTO();
                careerActDTO.setActName(actName);
                careerActDTO.setActDescription(actDescription);

                careerActDTOList.add(careerActDTO);
            }
            majorDetailDTO.setCareerAct(careerActDTOList);

            String job = CmmUtil.nvl((String) contentElement.get("job"));
            String qualifications = CmmUtil.nvl((String) contentElement.get("qualifications"));
            String interest = CmmUtil.nvl((String) contentElement.get("interest"));
            String property = CmmUtil.nvl((String) contentElement.get("property"));
            log.info("job : " + job);
            log.info("qualifications : " + qualifications);
            log.info("interest : " + interest);
            log.info("property : " + property);
            majorDetailDTO.setJob(job);
            majorDetailDTO.setQualifications(qualifications);
            majorDetailDTO.setInterest(interest);
            majorDetailDTO.setProperty(property);

            JSONArray enterField = (JSONArray) contentElement.get("enter_field");
            if (enterField == null) enterField = new JSONArray();
            log.info("enterField : " + enterField);

            List<EnterFieldDTO> enterFieldDTOList = new ArrayList<>();
            for (Object enterFieldElementObject : enterField) {
                JSONObject enterFieldElement = (JSONObject) enterFieldElementObject;
                String gradeuate = CmmUtil.nvl((String)enterFieldElement.get("gradeuate"));
                String description = CmmUtil.nvl((String)enterFieldElement.get("description"));
                log.info("gradeuate : " + gradeuate);
                log.info("description : " + description);
                EnterFieldDTO enterFieldDTO = new EnterFieldDTO();
                enterFieldDTO.setGradeuate(gradeuate);
                enterFieldDTO.setDescription(description);
                enterFieldDTOList.add(enterFieldDTO);
            }
            majorDetailDTO.setEnterField(enterFieldDTOList);

            JSONArray mainSubject = (JSONArray) contentElement.get("main_subject");
            if (mainSubject == null) mainSubject = new JSONArray();
            log.info("mainSubject : " + mainSubject);

            List<MainSubjectDTO> mainSubjectDTOList = new ArrayList<>();
            for (Object mainSubjectElementObject : mainSubject) {
                JSONObject mainSubjectElement = (JSONObject) mainSubjectElementObject;

                String sbjectNm = CmmUtil.nvl((String)mainSubjectElement.get("SBJECT_NM"));
                String sbjectSumry = CmmUtil.nvl((String)mainSubjectElement.get("SBJECT_SUMRY"));
                log.info("sbjectNm : " + sbjectNm);
                log.info("sbjectSumry : " + sbjectSumry);
                MainSubjectDTO mainSubjectDTO = new MainSubjectDTO();
                mainSubjectDTO.setSbjectNm(sbjectNm);
                mainSubjectDTO.setSbjectSumry(sbjectSumry);

                mainSubjectDTOList.add(mainSubjectDTO);
            }
            majorDetailDTO.setMainSubject(mainSubjectDTOList);

            JSONArray university = (JSONArray) contentElement.get("university");
            if (university == null) university = new JSONArray();
            log.info("university : " + university);

            List<UniversityDTO> universityDTOList = new ArrayList<>();
            for (Object universityElementObject : university) {
                JSONObject universityElement = (JSONObject) universityElementObject;

                String area = CmmUtil.nvl((String) universityElement.get("area"));
                String schoolURL = CmmUtil.nvl((String) universityElement.get("schoolURL"));
                String campusNm = CmmUtil.nvl((String) universityElement.get("campus_nm"));
                String majorName = CmmUtil.nvl((String) universityElement.get("majorName"));
                String schoolName = CmmUtil.nvl((String) universityElement.get("schoolName"));
                String totalCount = CmmUtil.nvl((String) universityElement.get("totalCount"));
                log.info("area : " + area);
                log.info("schoolURL : " + schoolURL);
                log.info("campusNm : " + campusNm);
                log.info("majorName : " + majorName);
                log.info("schoolName : " + schoolName);
                log.info("totalCount : " + totalCount);
                UniversityDTO universityDTO = new UniversityDTO();
                universityDTO.setArea(area);
                universityDTO.setSchoolURL(schoolURL);
                universityDTO.setCampusNm(campusNm);
                universityDTO.setMajorName(majorName);
                universityDTO.setSchoolName(schoolName);
                universityDTO.setTotalCount(totalCount);

                universityDTOList.add(universityDTO);
            }
            majorDetailDTO.setUniversity(universityDTOList);

        } catch (Exception e) {
            log.info("error occurred");
            e.printStackTrace();
        }

        log.info(this.getClass().getName() + ".getMajorInfoDetail End!");

        return majorDetailDTO;
    }
}
