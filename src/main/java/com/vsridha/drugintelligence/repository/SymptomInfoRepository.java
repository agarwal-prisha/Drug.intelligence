package com.vsridha.drugintelligence.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.vsridha.drugintelligence.entity.SymptomInfo;

@Repository

public interface SymptomInfoRepository extends MongoRepository<SymptomInfo,String>{
	
	/**
    * Find by exact symptom match
    */
   List<SymptomInfo> findBySymptom(String symptom);
   
   /**
    * Find by symptom containing text (case-insensitive)
    */
   @Query("{ 'symptom': { $regex: ?0, $options: 'i' } }")
   List<SymptomInfo> findBySymptomContaining(String symptomText);
   
   /**
    * Find by urgency level
    */
   List<SymptomInfo> findByUrgencyLevel(String urgencyLevel);
   
   /**
    * Find urgent symptoms (high or emergency)
    */
   @Query("{ 'urgencyLevel': { $in: ['high', 'emergency'] } }")
   List<SymptomInfo> findUrgentSymptoms();
   
   /**
    * Find by possible condition
    */
   @Query("{ 'possibleConditions': { $regex: ?0, $options: 'i' } }")
   List<SymptomInfo> findByPossibleCondition(String condition);
   
   /**
    * Find by OTC treatment option
    */
   @Query("{ 'otcOptions': { $regex: ?0, $options: 'i' } }")
   List<SymptomInfo> findByOtcOption(String medication);
   
   /**
    * Find by prescription treatment option
    */
   @Query("{ 'prescriptionOptions': { $regex: ?0, $options: 'i' } }")
   List<SymptomInfo> findByPrescriptionOption(String medication);
   
   /**
    * Find all symptoms with OTC options
    */
   @Query("{ 'otcOptions': { $ne: null, $not: { $size: 0 } } }")
   List<SymptomInfo> findAllWithOtcOptions();
   
   /**
    * Find all symptoms requiring prescription
    */
   @Query("{ 'prescriptionOptions': { $ne: null, $not: { $size: 0 } } }")
   List<SymptomInfo> findAllRequiringPrescription();
   
   /**
    * Count by urgency level
    */
   long countByUrgencyLevel(String urgencyLevel);
   
   /**
    * Find all symptoms ready for embedding
    * (have symptom and possible conditions)
    */
   @Query("{ 'symptom': { $ne: null, $ne: '' }, 'possibleConditions': { $ne: null, $not: { $size: 0 } } }")
   List<SymptomInfo> findAllReadyForEmbedding();


}
