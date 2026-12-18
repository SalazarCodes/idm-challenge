package org.challenge.idm.infrastructure.adapter.out.h2.repository;

import org.challenge.idm.infrastructure.adapter.out.h2.entity.StudentEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Repositorio Spring Data R2DBC para la tabla alumno en H2.
 * Solo activo en el perfil local.
 */
@Repository
public interface StudentR2dbcRepository extends ReactiveCrudRepository<StudentEntity, String> {

    //@Query("SELECT * FROM alumno WHERE estado = :estado")
    Flux<StudentEntity> findByEstado(@Param("estado") String estado);

    @Query("""
           UPDATE alumno
           SET nombre = :nombre,
               apellido = :apellido,
               estado = :estado,
               edad = :edad
           WHERE id = :id
           """)
    Mono<Integer> updateStudent(
            @Param("id") String id,
            @Param("nombre") String nombre,
            @Param("apellido") String apellido,
            @Param("estado") String estado,
            @Param("edad") Integer edad
    );
}
