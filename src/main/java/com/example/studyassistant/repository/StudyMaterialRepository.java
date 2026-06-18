package com.example.studyassistant.repository;

import com.example.studyassistant.entity.StudyMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudyMaterialRepository extends JpaRepository<StudyMaterial, Long> {

    List<StudyMaterial> findAllByOrderByCreatedAtDesc();

    @Query(
            value = """
                    SELECT *
                    FROM study_materials
                    WHERE LOWER(title) LIKE LOWER(CONCAT('%', :query, '%'))
                       OR LOWER(category) LIKE LOWER(CONCAT('%', :query, '%'))
                       OR LOWER(tags) LIKE LOWER(CONCAT('%', :query, '%'))
                       OR LOWER(content) LIKE LOWER(CONCAT('%', :query, '%'))
                    ORDER BY created_at DESC
                    """,
            nativeQuery = true
    )
    List<StudyMaterial> searchMaterials(@Param("query") String query);
}