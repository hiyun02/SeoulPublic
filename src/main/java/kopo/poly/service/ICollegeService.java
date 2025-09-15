package kopo.poly.service;


import kopo.poly.dto.CollegeDTO;
import kopo.poly.dto.MapDTO;

import java.util.List;

public interface ICollegeService {

    void CollegeInsert() throws Exception;
    List<CollegeDTO> sortCollegeInfoByDistFromUserAddr(MapDTO userMapDTO) throws Exception;


}
