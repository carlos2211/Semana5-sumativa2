package com.duoc.recetas.media.repository;

import com.duoc.recetas.media.model.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MediaFileRepository extends JpaRepository<MediaFile, Long> {
    List<MediaFile> findByRecetaId(Long recetaId);
    List<MediaFile> findByRecetaIdAndTipo(Long recetaId, String tipo);
    void deleteByRecetaId(Long recetaId);
}
