package com.project.exhibition_management.Contoller;

import com.project.exhibition_management.DTO.Exhibition.ExhibitionMapper;
import com.project.exhibition_management.DTO.Exhibition.ExhibitionRequest;
import com.project.exhibition_management.DTO.Exhibition.ExhibitionResponse;
import com.project.exhibition_management.DTO.Exhibition.ExhibitionUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Validated
@RequestMapping("/api/exhibition/")
public class ExhibitionController {
    @Autowired
    private com.project.exhibition_management.service.ExhibitionService exhibitionService;

    @Autowired
    private ExhibitionMapper exhibitionMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExhibitionResponse createExhibition(@Valid @RequestBody ExhibitionRequest request) {
        ExhibitionResponse response = exhibitionService.createExhibition(request);
        return response;
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<ExhibitionResponse> getExhibitionById(@Valid @PathVariable Long id){
        Optional<ExhibitionResponse> response = exhibitionService.getExhibitionById(id);
        return response;
    }

    @GetMapping("/get")
    @ResponseStatus(HttpStatus.OK)
    public List<ExhibitionResponse> getExhibitionsInfo(){
        List<ExhibitionResponse> responses = exhibitionService.getAllExhibitions();
        return responses;
    }

    @PutMapping("/update/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void updateExhibition(@PathVariable String title, @Valid @RequestBody ExhibitionUpdateRequest request) {
        exhibitionService.updateExhibition(title, request);
    }

    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteExhibition(Long id){
        exhibitionService.deleteExhibition(id);
    }
}
