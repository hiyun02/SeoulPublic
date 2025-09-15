package kopo.poly.repository;

import kopo.poly.repository.entity.CollegeEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollegeRepository extends MongoRepository<CollegeEntity,String> {

}
