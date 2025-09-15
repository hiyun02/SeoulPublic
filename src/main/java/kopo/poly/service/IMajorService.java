package kopo.poly.service;

import kopo.poly.dto.MajorDTO.MajorListDTO;
import kopo.poly.dto.MajorDTO.MajorRequestDTO;
import kopo.poly.dto.MajorDTO.MajorDetailDTO;

import java.util.List;
public interface IMajorService {

    List<MajorListDTO> getMajorInfoList(MajorRequestDTO pDTO) throws Exception;

    MajorDetailDTO getMajorInfoDetail(MajorRequestDTO pDTO) throws Exception;
}
