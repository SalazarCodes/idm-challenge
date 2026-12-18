package org.challenge.idm.infrastructure.adapter.in.web.mapper;

import org.mapstruct.Mapper;
import org.challenge.idm.application.dto.StudentResponseDTO;
import org.challenge.idm.infrastructure.adapter.in.web.model.StudentResponse;

/**
 * Mapper from infrastructure web layer.
 * Converts application DTO (StudentResponseDTO) to HTTP response entity (StudentResponse).
 * Decouples the application layer from the final representation received by the client.
 */
@Mapper(componentModel = "spring")
public interface StudentResponseMapper {

    /**
     * Converts StudentResponseDTO (application layer) → StudentResponse (web infrastructure layer).
     *
     * @param dto DTO coming from the use case
     * @return HTTP response entity ready to serialize to client
     */
    StudentResponse toResponse(StudentResponseDTO dto);
}
