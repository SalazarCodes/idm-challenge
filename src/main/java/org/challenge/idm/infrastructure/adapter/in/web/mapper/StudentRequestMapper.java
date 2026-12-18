package org.challenge.idm.infrastructure.adapter.in.web.mapper;

import org.mapstruct.Mapper;
import org.challenge.idm.application.dto.StudentRequestDTO;
import org.challenge.idm.infrastructure.adapter.in.web.model.StudentRequest;

/**
 * Mapper from infrastructure web layer.
 * Converts HTTP input entity (StudentRequest) to application DTO (StudentRequestDTO).
 * Decouples what the client sends from what the application layer knows.
 */
@Mapper(componentModel = "spring")
public interface StudentRequestMapper {

    /**
     * Converts StudentRequest (web infrastructure layer) → StudentRequestDTO (application layer).
     *
     * @param request HTTP input entity from client
     * @return DTO ready to be processed by the use case
     */
    StudentRequestDTO toDto(StudentRequest request);
}
