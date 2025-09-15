package kopo.poly.repository.entity;

import kopo.poly.dto.CollegeDTO;
import kopo.poly.dto.MapDTO;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "COLLEGE")
public class CollegeEntity {

    @Id
    private String collegeSeq;

    @Field(name = "nameKor")
    private String nameKor;

    @Field(name = "cate1Name")
    private String cate1Name;

    @Field(name = "branch")
    private String branch;

    @Field(name = "state")
    private String state;

    @Field(name = "type")
    private String type;

    @Field(name = "addKor")
    private String addKor;

    @Field(name = "tel")
    private String tel;

    @Field(name = "fax")
    private String fax;

    @Field(name = "hp")
    private String hp;

    @Field(name = "point")
    private MapDTO point;

}
