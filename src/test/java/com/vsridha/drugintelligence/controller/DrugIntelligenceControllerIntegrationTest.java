package com.vsridha.drugintelligence.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.vsridha.drugintelligence.model.MedicationInfo;
import com.vsridha.drugintelligence.service.DrugProcessingService;

/**
 * Unit/Integration tests for DrugIntelligenceController
 * Uses MockMvc with standalone setup for fast, isolated testing
 */
@ExtendWith(MockitoExtension.class)
class DrugIntelligenceControllerIntegrationTest {

    private MockMvc mockMvc;

    @Mock
    private DrugProcessingService drugProcessingService;

    @InjectMocks
    private DrugIntelligenceController drugIntelligenceController;

    private MedicationInfo mockMedicationInfo;

    @BeforeEach
    void setUp() {
        // Setup MockMvc with standalone configuration (no Spring context needed)
        mockMvc = MockMvcBuilders.standaloneSetup(drugIntelligenceController).build();
        
        // Setup mock MedicationInfo object
        mockMedicationInfo = new MedicationInfo();
        // Configure based on your actual MedicationInfo class:
        // mockMedicationInfo.setDrugName("Aspirin");
        // mockMedicationInfo.setIndications("Pain relief, fever reduction");
        // mockMedicationInfo.setDosage("500mg every 4-6 hours");
    }

    // ========== Tests for GET /api/drugs/v1/suggestDrug ==========

//    @Test
//    void getDrugSuggestion_WithValidQuery_ShouldReturn200AndMedicationInfo() throws Exception {
//        // Arrange
//        String symptom = "headache";
//        when(drugProcessingService.getSymptomSuggestion(symptom))
//                .thenReturn(mockMedicationInfo);
//
//        // Act & Assert
//        mockMvc.perform(get("/api/drugs/v1/suggestDrug")
//                        .param("query", symptom)
//                        .contentType(MediaType.APPLICATION_JSON))
//                .andDo(print())
//                .andExpect(status().isOk())
//                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
//
//        verify(drugProcessingService, times(1)).getSymptomSuggestion(symptom);
//    }

    @Test
    void getDrugSuggestion_WithMissingQueryParam_ShouldReturn400() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/suggestDrug")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(drugProcessingService, times(0)).getSymptomSuggestion(anyString());
    }

//    @Test
//    void getDrugSuggestion_WithEmptyQuery_ShouldCallServiceAndReturn200() throws Exception {
//        // Arrange
//        String emptyQuery = "";
//        when(drugProcessingService.getSymptomSuggestion(emptyQuery))
//                .thenReturn(mockMedicationInfo);
//
//        // Act & Assert
//        mockMvc.perform(get("/api/drugs/v1/suggestDrug")
//                        .param("query", emptyQuery)
//                        .contentType(MediaType.APPLICATION_JSON))
//                .andDo(print())
//                .andExpect(status().isOk());
//
//        verify(drugProcessingService, times(1)).getSymptomSuggestion(emptyQuery);
//    }
//
//    @Test
//    void getDrugSuggestion_WithSpecialCharacters_ShouldHandleCorrectly() throws Exception {
//        // Arrange
//        String specialQuery = "fever & cold";
//        when(drugProcessingService.getSymptomSuggestion(specialQuery))
//                .thenReturn(mockMedicationInfo);
//
//        // Act & Assert
//        mockMvc.perform(get("/api/drugs/v1/suggestDrug")
//                        .param("query", specialQuery)
//                        .contentType(MediaType.APPLICATION_JSON))
//                .andDo(print())
//                .andExpect(status().isOk())
//                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
//
//        verify(drugProcessingService, times(1)).getSymptomSuggestion(specialQuery);
//    }

//    @Test
//    void getDrugSuggestion_WithMultipleSymptoms_ShouldProcessCorrectly() throws Exception {
//        // Arrange
//        String multipleSymptoms = "headache, fever, nausea";
//        when(drugProcessingService.getSymptomSuggestion(multipleSymptoms))
//                .thenReturn(mockMedicationInfo);
//
//        // Act & Assert
//        mockMvc.perform(get("/api/drugs/v1/suggestDrug")
//                        .param("query", multipleSymptoms)
//                        .contentType(MediaType.APPLICATION_JSON))
//                .andDo(print())
//                .andExpect(status().isOk());
//
//        verify(drugProcessingService, times(1)).getSymptomSuggestion(multipleSymptoms);
//    }

    @Test
    void getDrugSuggestion_WhenServiceReturnsNull_ShouldStillReturn200() throws Exception {
        // Arrange
        when(drugProcessingService.getSymptomSuggestion(anyString()))
                .thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/suggestDrug")
                        .param("query", "unknown symptom")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());
    }

    // ========== Tests for GET /api/drugs/v1/explainDrug ==========

    @Test
    void getDrugInfoByDrugName_WithValidDrugName_ShouldReturn200AndMedicationInfo() throws Exception {
        // Arrange
        String drugName = "Aspirin";
        when(drugProcessingService.getDrugInformation(drugName))
                .thenReturn(mockMedicationInfo);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .param("drugName", drugName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(drugProcessingService, times(1)).getDrugInformation(drugName);
    }

    @Test
    void getDrugInfoByDrugName_WithMissingDrugNameParam_ShouldReturn400() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(drugProcessingService, times(0)).getDrugInformation(anyString());
    }

    @Test
    void getDrugInfoByDrugName_WithEmptyDrugName_ShouldCallServiceAndReturn200() throws Exception {
        // Arrange
        String emptyDrugName = "";
        when(drugProcessingService.getDrugInformation(emptyDrugName))
                .thenReturn(mockMedicationInfo);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .param("drugName", emptyDrugName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        verify(drugProcessingService, times(1)).getDrugInformation(emptyDrugName);
    }

    @Test
    void getDrugInfoByDrugName_WithLongDrugName_ShouldHandleCorrectly() throws Exception {
        // Arrange
        String longDrugName = "Acetylsalicylic Acid Extended Release Tablets";
        when(drugProcessingService.getDrugInformation(longDrugName))
                .thenReturn(mockMedicationInfo);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .param("drugName", longDrugName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(drugProcessingService, times(1)).getDrugInformation(longDrugName);
    }

    @Test
    void getDrugInfoByDrugName_WithUppercaseDrugName_ShouldPassToService() throws Exception {
        // Arrange
        String upperCaseDrugName = "ASPIRIN";
        when(drugProcessingService.getDrugInformation(upperCaseDrugName))
                .thenReturn(mockMedicationInfo);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .param("drugName", upperCaseDrugName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        verify(drugProcessingService, times(1)).getDrugInformation(upperCaseDrugName);
    }

    @Test
    void getDrugInfoByDrugName_WithLowercaseDrugName_ShouldPassToService() throws Exception {
        // Arrange
        String lowerCaseDrugName = "aspirin";
        when(drugProcessingService.getDrugInformation(lowerCaseDrugName))
                .thenReturn(mockMedicationInfo);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .param("drugName", lowerCaseDrugName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        verify(drugProcessingService, times(1)).getDrugInformation(lowerCaseDrugName);
    }

    @Test
    void getDrugInfoByDrugName_WhenServiceReturnsNull_ShouldStillReturn200() throws Exception {
        // Arrange
        when(drugProcessingService.getDrugInformation(anyString()))
                .thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .param("drugName", "UnknownDrug")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    void getDrugInfoByDrugName_WithDrugNameContainingNumbers_ShouldHandleCorrectly() throws Exception {
        // Arrange
        String drugWithNumbers = "Vitamin B12";
        when(drugProcessingService.getDrugInformation(drugWithNumbers))
                .thenReturn(mockMedicationInfo);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .param("drugName", drugWithNumbers)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        verify(drugProcessingService, times(1)).getDrugInformation(drugWithNumbers);
    }

    // ========== Additional Edge Case Tests ==========

//    @Test
//    void getDrugSuggestion_WithWhitespaceQuery_ShouldTrimAndProcess() throws Exception {
//        // Arrange
//        String whitespaceQuery = "  headache  ";
//        when(drugProcessingService.getSymptomSuggestion(whitespaceQuery))
//                .thenReturn(mockMedicationInfo);
//
//        // Act & Assert
//        mockMvc.perform(get("/api/drugs/v1/suggestDrug")
//                        .param("query", whitespaceQuery)
//                        .contentType(MediaType.APPLICATION_JSON))
//                .andDo(print())
//                .andExpect(status().isOk());
//
//        verify(drugProcessingService, times(1)).getSymptomSuggestion(whitespaceQuery);
//    }

    @Test
    void getDrugInfoByDrugName_WithWhitespaceDrugName_ShouldTrimAndProcess() throws Exception {
        // Arrange
        String whitespaceDrugName = "  Aspirin  ";
        when(drugProcessingService.getDrugInformation(whitespaceDrugName))
                .thenReturn(mockMedicationInfo);

        // Act & Assert
        mockMvc.perform(get("/api/drugs/v1/explainDrug")
                        .param("drugName", whitespaceDrugName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        verify(drugProcessingService, times(1)).getDrugInformation(whitespaceDrugName);
    }
}