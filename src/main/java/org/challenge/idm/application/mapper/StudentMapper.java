package org.challenge.idm.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.challenge.idm.application.dto.StudentRequestDTO;
import org.challenge.idm.application.dto.StudentResponseDTO;
import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.model.StudentStatus;
import java.util.UUID;

/**
 * Mapper between DTO and Student domain model.
 * Located in the application layer and invoked from the input adapter (Controller).
 */
@Mapper(componentModel = "spring")
public interface StudentMapper {

    /**
     * Converts StudentRequestDTO to Student (domain).
     * The id is automatically generated with UUID.
     */
    default Student toDomain(StudentRequestDTO dto) {
        String id = resolveId(dto.id());
        return toDomainWithId(id, dto);
    }

    @Mapping(target = "estado", expression = "java(toStatus(dto.estado()))")
    @Mapping(target = "id", source = "id")
    Student toDomainWithId(String id, StudentRequestDTO dto);

    default String resolveId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return UUID.randomUUID().toString();
        }
        return id.trim();
    }

    default StudentStatus toStatus(String estado) {
        return StudentStatus.valueOf(estado.toUpperCase());
    }

    /**
     * Converts Student (domain) to StudentResponseDTO.
     */
    StudentResponseDTO toResponse(Student student);
}
