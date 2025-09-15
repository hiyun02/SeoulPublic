package kopo.poly.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import kopo.poly.dto.CollegeDTO;
import kopo.poly.dto.MapDTO;
import kopo.poly.repository.CollegeRepository;
import kopo.poly.repository.entity.CollegeEntity;
import kopo.poly.service.ICollegeService;
import kopo.poly.util.CmmUtil;
import kopo.poly.util.DistanceUtil;
import kopo.poly.util.GeocoderUtil;
import kopo.poly.util.XmlParsingUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;
import java.util.List;


@Slf4j
@RequiredArgsConstructor
@Service
public class CollegeService implements ICollegeService {

    private final CollegeRepository collegeRepository;
    private final String key = "615466436b6b6267373864494e7758";
    private final String apiHostProc = "http://openapi.seoul.go.kr:8088/";
    private final String apiEndPoint = "/xml/SebcCollegeInfoKor/1/1000/";

    @Override
    public void CollegeInsert() throws Exception {

        log.info(getClass().getName() + "CollegeInsert start");

        collegeRepository.deleteAll();

        ArrayList<CollegeDTO> rList = new ArrayList<>();
        // parsing할 url 지정(API 키 포함해서)
        String url = apiHostProc + key + apiEndPoint;

        DocumentBuilderFactory dbFactoty = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactoty.newDocumentBuilder();
        Document doc = dBuilder.parse(url);

        // 제일 첫번째 태그
        doc.getDocumentElement().normalize();
        NodeList nList = doc.getElementsByTagName("row");
        log.info("row 크기 " + nList.getLength());

        // 파싱할 tag
        for (int temp = 0; temp < nList.getLength(); temp++) {
            try {
                Node nNode = nList.item(temp);
                Element eElement = (Element) nNode;
                CollegeDTO cDTO = new CollegeDTO();


                String state = CmmUtil.nvl(XmlParsingUtil.getTagValue("STATE", eElement));
                if (state.equals("폐교")) continue;
                String addKor = CmmUtil.nvl(XmlParsingUtil.getTagValue("ADD_KOR", eElement));
                MapDTO point = GeocoderUtil.geocoder(addKor);
                if (point == null) continue;

                String cate1Name = CmmUtil.nvl(XmlParsingUtil.getTagValue("CATE1_NAME", eElement));
                String nameKor = CmmUtil.nvl(XmlParsingUtil.getTagValue("NAME_KOR", eElement));
                String branch = CmmUtil.nvl(XmlParsingUtil.getTagValue("BRANCH", eElement));
                String type = CmmUtil.nvl(XmlParsingUtil.getTagValue("TYPE", eElement));
                String tel = CmmUtil.nvl(XmlParsingUtil.getTagValue("TEL", eElement));
                String fax = CmmUtil.nvl(XmlParsingUtil.getTagValue("FAX", eElement));
                String hp = CmmUtil.nvl(XmlParsingUtil.getTagValue("HP", eElement));


                cDTO.setCate1Name(cate1Name);
                cDTO.setNameKor(nameKor);
                cDTO.setBranch(branch);
                cDTO.setState(state);
                cDTO.setType(type);
                cDTO.setAddKor(addKor);
                cDTO.setTel(tel);
                cDTO.setFax(fax);
                cDTO.setHp(hp);
                cDTO.setPoint(point);


                rList.add(cDTO);

            } catch (NullPointerException e) {
                continue;
            }

        }

        // rList 담긴 값들 확인 후 entity에 담아서 save
        log.info("데이터베이스에 실제로 저장할 데이터 리스트 크기 : " + rList.size());
        for (CollegeDTO rDTO : rList) {
            CollegeEntity cEntity = CollegeEntity.builder()
                    .nameKor(rDTO.getNameKor()).cate1Name(rDTO.getCate1Name()).branch(rDTO.getBranch())
                    .state(rDTO.getState()).type(rDTO.getType()).addKor(rDTO.getAddKor())
                    .tel(rDTO.getTel()).fax(rDTO.getFax()).hp(rDTO.getHp())
                    .point(rDTO.getPoint())
                    .build();
            collegeRepository.save(cEntity);
        }

        log.info(getClass().getName() + "CollegeInsert end");

    }

    @Override
    public List<CollegeDTO> sortCollegeInfoByDistFromUserAddr(MapDTO userMapDTO) throws Exception {

        List<CollegeEntity> rEntityList = collegeRepository.findAll();
        List<CollegeDTO> rList = new ObjectMapper().convertValue(rEntityList, new TypeReference<List<CollegeDTO>>() {});

        if (userMapDTO == null) {
            log.info("GeoCoder's Result Data is Null");
            return rList;
        } else {
            log.info("userLon : " + userMapDTO.getX() + ", userLat :" + userMapDTO.getY());
            rList = DistanceUtil.sortByLatLon(rList, userMapDTO);
        }

        return rList;
    }

}
