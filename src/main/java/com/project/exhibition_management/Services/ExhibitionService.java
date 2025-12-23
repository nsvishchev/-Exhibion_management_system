package com.project.exhibition_management.service;

import com.project.exhibition_management.DTO.Exhibition.ExhibitionMapper;
import com.project.exhibition_management.DTO.Exhibition.ExhibitionRequest;
import com.project.exhibition_management.DTO.Exhibition.ExhibitionResponse;
import com.project.exhibition_management.DTO.Exhibition.ExhibitionUpdateRequest;
import com.project.exhibition_management.Entity.Exhibition;
import com.project.exhibition_management.Entity.ExhibitionStatus;
import com.project.exhibition_management.Repository.ExhibitionRepository;
import com.project.exhibition_management.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ExhibitionService {

    private final ExhibitionRepository exhibitionRepository;
    private final UserRepository userRepository;
    private final ExhibitionMapper exhibitionMapper;

    public ExhibitionResponse createExhibition(ExhibitionRequest request) {
        val exhibition = exhibitionMapper.toEntity(request);
        exhibitionRepository.save(exhibition);
        return exhibitionMapper.toResponse(exhibition);
    }

    public List<ExhibitionResponse> getAllExhibitions() {
        List<Exhibition> exhibitions = exhibitionRepository.findAll();

        return exhibitions.stream()
                .map(exhibitionMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<ExhibitionResponse> getExhibitionsByStatus(ExhibitionStatus status) {
        List<Exhibition> exhibitions = exhibitionRepository.findByStatus(status);

        return exhibitions.stream()
                .map(exhibitionMapper::toResponse)
                .collect(Collectors.toList());
    }

    public Optional<ExhibitionResponse> getExhibitionById(Long id) {
        Optional<Exhibition> exhibitionOpt = exhibitionRepository.findById(id);

        if (exhibitionOpt.isPresent()) {
            ExhibitionResponse response = exhibitionMapper.toResponse(exhibitionOpt.get());
            return Optional.of(response);
        }

        return Optional.empty();
    }

    public ExhibitionResponse updateExhibitionStatus(Long id, ExhibitionStatus status) {
        Exhibition exhibition = exhibitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exhibition not found with id: " + id));

        exhibition.setStatus(status);
        exhibition.setUpdatedAt(LocalDateTime.now());
        exhibitionRepository.save(exhibition);
        return exhibitionMapper.toResponse(exhibition);
    }

    public void updateExhibition(String title,ExhibitionUpdateRequest  request){
        Optional<Exhibition> exhibitionOld = exhibitionRepository.findByTitle(title);
        exhibitionMapper.updateEntity(title,request);
    }

    public void deleteExhibition(Long id) {
        exhibitionRepository.deleteById(id);
    }
}