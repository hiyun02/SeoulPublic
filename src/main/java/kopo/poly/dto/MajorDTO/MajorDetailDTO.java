package kopo.poly.dto.MajorDTO;

import kopo.poly.dto.MajorDTO.MajorDetailElement.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class MajorDetailDTO {
    //상세조회 응답 변수
    private String major;
    private String salary;
    private String employment;
    private String department;
    private String summary;

    private List<RelateSubjectDTO> relateSubject;
    private List<CareerActDTO> careerAct;

    private String job;
    private String qualifications;
    private String interest;
    private String property;

    private List<EnterFieldDTO> enterField;
    private List<MainSubjectDTO> mainSubject;
    private List<UniversityDTO> university;

}
