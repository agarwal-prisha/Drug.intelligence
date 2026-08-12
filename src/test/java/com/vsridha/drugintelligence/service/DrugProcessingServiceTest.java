//package com.vsridha.drugintelligence.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.doNothing;
//import static org.mockito.Mockito.times;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.util.Collections;
//import java.util.List;
//import java.util.Set;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import com.vsridha.drugintelligence.dto.DrugDTO;
//import com.vsridha.drugintelligence.dto.EntityTransformer;
//import com.vsridha.drugintelligence.entity.DrugInfo;
//import com.vsridha.drugintelligence.exceptions.DrugNotFoundException;
//import com.vsridha.drugintelligence.model.FuzzySearchResult;
//import com.vsridha.drugintelligence.model.MedicationInfo;
//import com.vsridha.drugintelligence.model.RAGDrugInfo;
//import com.vsridha.drugintelligence.model.RAGResponse;
//import com.vsridha.drugintelligence.model.SourceAttribution;
//import com.vsridha.drugintelligence.repository.DrugInfoRepository;
//
//@ExtendWith(MockitoExtension.class)
//class DrugProcessingServiceTest {
//
//	    @Mock
//	    private DrugInfoRepository drugInfoRepository;
//
//	    @Mock
//	    private SymptomRAGService drugRAGService;
//
//	    @Mock
//	    private EntityTransformer entityTransformer;
//
//	    @Mock
//	    private FuzzySearchService fuzzySearchService;
//
//	    @Mock
//	    private SymptomBasedSearchService symptomService;
//
//	    @InjectMocks
//	    private DrugProcessingService drugProcessingService;
//
//	    private DrugInfo mockDrugInfo;
//	    private MedicationInfo mockMedicationInfo;
//	    private RAGResponse mockRAGResponse;
//	    private FuzzySearchResult mockFuzzySearchResult;
//
//	    @BeforeEach
//	    void setUp() {
//	        // Setup mock DrugInfo
//	        mockDrugInfo = new DrugInfo();
//	        mockDrugInfo.setId("drug123");
//	        mockDrugInfo.setDrugName("Aspirin");
//	        mockDrugInfo.setGenericName(List.of("Acetylsalicylic Acid"));
//	        mockDrugInfo.setBrandNames("Bayer");
//
//	        // Setup mock MedicationInfo
//	        mockMedicationInfo = MedicationInfo.builder()
//	                .drugName("Aspirin")
//	                .genericName(List.of("Acetylsalicylic Acid"))
//	                .description("Pain reliever")
//	                .build();
//
//	        // Setup mock RAGDrugInfo
//	        RAGDrugInfo ragDrugInfo = new RAGDrugInfo();
//	        ragDrugInfo.setDescription("**\n- Pain reliever and fever reducer");
//	        ragDrugInfo.setIndications("**\n- Headache, fever");
//	        ragDrugInfo.setSideEffects("**\n- Stomach upset");
//	        ragDrugInfo.setContraindications("**\n- Bleeding disorders");
//	        ragDrugInfo.setMedicalDisclaimer("**\n- Consult doctor");
//
//	        // Setup mock RAGResponse
//	        mockRAGResponse = RAGResponse.builder()
//	                .ragDrugInfo(ragDrugInfo)
//	                .sources(Set.of(SourceAttribution.builder().drugName("Aspirin").build()))
//	                .confidenceScore(0.85)
//	                .build();
//
//	        // Setup mock FuzzySearchResult
//	        mockFuzzySearchResult = new FuzzySearchResult(mockDrugInfo, 0.95, 1);
//	    }
//
//	    // ========== Tests for getSymptomSuggestion ==========
//
//	    @Test
//	    void getSymptomSuggestion_WithValidSymptom_ShouldReturnMedicationInfo() {
//	        // Arrange
//	        String symptom = "headache";
//	        when(symptomService.getSymptomSuggestion(symptom)).thenReturn(mockMedicationInfo);
//
//	        // Act
//	        MedicationInfo result = drugProcessingService.getSymptomSuggestion(symptom);
//
//	        // Assert
//	        assertNotNull(result);
//	        assertEquals("Aspirin", result.getDrugName());
//	        verify(symptomService, times(1)).getSymptomSuggestion(symptom);
//	    }
//
//	    @Test
//	    void getSymptomSuggestion_WithEmptySymptom_ShouldCallService() {
//	        // Arrange
//	        String emptySymptom = "";
//	        when(symptomService.getSymptomSuggestion(emptySymptom)).thenReturn(mockMedicationInfo);
//
//	        // Act
//	        MedicationInfo result = drugProcessingService.getSymptomSuggestion(emptySymptom);
//
//	        // Assert
//	        assertNotNull(result);
//	        verify(symptomService, times(1)).getSymptomSuggestion(emptySymptom);
//	    }
//
//	    // ========== Tests for getDrugInformation ==========
//
//	    @Test
//	    void getDrugInformation_WithValidDrugName_ShouldReturnMedicationInfo() {
//	        // Arrange
//	        String drugName = "Aspirin";
//	        when(fuzzySearchService.searchDrugs(drugName, 0.70, 1))
//	                .thenReturn(List.of(mockFuzzySearchResult));
//	        doNothing().when(drugRAGService).ensureDrugInVectorStore(any());
//	        when(drugRAGService.generateRAGResponse(drugName)).thenReturn(mockRAGResponse);
//
//	        // Act
//	        MedicationInfo result = drugProcessingService.getDrugInformation(drugName);
//
//	        // Assert
//	        assertNotNull(result);
//	        assertEquals("Aspirin", result.getDrugName());
//	        assertNotNull(result.getDescription());
//	        assertFalse(result.getDescription().contains("**"));
//	        verify(fuzzySearchService, times(1)).searchDrugs(drugName, 0.70, 1);
//	        verify(drugRAGService, times(1)).ensureDrugInVectorStore(mockDrugInfo);
//	        verify(drugRAGService, times(1)).generateRAGResponse(drugName);
//	    }
//
//	    @Test
//	    void getDrugInformation_WhenFuzzySearchReturnsEmpty_ShouldThrowException() {
//	        // Arrange
//	        String drugName = "UnknownDrug";
//	        when(fuzzySearchService.searchDrugs(drugName, 0.70, 1))
//	                .thenReturn(Collections.emptyList());
//
//	        // Act & Assert
//	        assertThrows(DrugNotFoundException.class, () -> 
//	                drugProcessingService.getDrugInformation(drugName));
//	    }
//
//	    @Test
//	    void getDrugInformation_WhenRAGResponseIsNull_ShouldReturnErrorMessage() {
//	        // Arrange
//	        String drugName = "Aspirin";
//	        RAGResponse nullRAGResponse = RAGResponse.builder()
//	                .ragDrugInfo(null)
//	                .build();
//	        
//	        when(fuzzySearchService.searchDrugs(drugName, 0.70, 1))
//	                .thenReturn(List.of(mockFuzzySearchResult));
//	        doNothing().when(drugRAGService).ensureDrugInVectorStore(any());
//	        when(drugRAGService.generateRAGResponse(drugName)).thenReturn(nullRAGResponse);
//
//	        // Act
//	        MedicationInfo result = drugProcessingService.getDrugInformation(drugName);
//
//	        // Assert
//	        assertNotNull(result);
//	        assertNotNull(result.getErrorMessage());
//	        assertTrue(result.getErrorMessage().contains("error occurred"));
//	    }
//
//	    @Test
//	    void getDrugInformation_ShouldRemoveMarkdownFormatting() {
//	        // Arrange
//	        String drugName = "Aspirin";
//	        when(fuzzySearchService.searchDrugs(drugName, 0.70, 1))
//	                .thenReturn(List.of(mockFuzzySearchResult));
//	        doNothing().when(drugRAGService).ensureDrugInVectorStore(any());
//	        when(drugRAGService.generateRAGResponse(drugName)).thenReturn(mockRAGResponse);
//
//	        // Act
//	        MedicationInfo result = drugProcessingService.getDrugInformation(drugName);
//
//	        // Assert
//	        assertFalse(result.getDescription().contains("**"));
//	        assertFalse(result.getIndications().contains("**"));
//	        assertFalse(result.getSideEffects().contains("**"));
//	    }
//
//	    // ========== Tests for updateDrug ==========
//
//	    @Test
//	    void updateDrug_WithValidDTO_ShouldReturnUpdatedDTO() {
//	        // Arrange
//	        DrugDTO inputDTO = new DrugDTO();
//	        inputDTO.setDrugName("Aspirin");
//	        
//	        DrugDTO outputDTO = new DrugDTO();
//	        outputDTO.setDrugName("Aspirin");
//	        outputDTO.setId("drug123");
//
//	        when(entityTransformer.convertToEntity(inputDTO)).thenReturn(mockDrugInfo);
//	        when(drugInfoRepository.save(mockDrugInfo)).thenReturn(mockDrugInfo);
//	        when(entityTransformer.convertToDTO(mockDrugInfo)).thenReturn(outputDTO);
//
//	        // Act
//	        DrugDTO result = drugProcessingService.updateDrug(inputDTO);
//
//	        // Assert
//	        assertNotNull(result);
//	        assertEquals("Aspirin", result.getDrugName());
//	        assertEquals("drug123", result.getId());
//	        verify(entityTransformer, times(1)).convertToEntity(inputDTO);
//	        verify(drugInfoRepository, times(1)).save(mockDrugInfo);
//	        verify(entityTransformer, times(1)).convertToDTO(mockDrugInfo);
//	    }
//	}
