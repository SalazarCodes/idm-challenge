package org.challenge.idm.infrastructure.adapter.out.h2.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Entidad R2DBC para la tabla alumno en H2.
 * Implementa Persistable<String> para forzar siempre INSERT,
 * ya que el id se genera externamente (UUID) antes de llamar a save().
 * Sin Persistable, R2DBC detecta id no nulo y hace UPDATE fallando.
 */
@Table("alumno")
@Getter
@AllArgsConstructor
public class StudentEntity implements Persistable<String> {

    @Id
    @Column("id")
    private final String id;

    @Column("nombre")
    private final String nombre;

    @Column("apellido")
    private final String apellido;

    @Column("estado")
    private final String estado;

    @Column("edad")
    private final Integer edad;

    /**
     * Siempre retorna true porque el id se genera antes de persistir.
     * Esto le indica a Spring Data R2DBC que debe hacer INSERT y no UPDATE.
     */
    @Override
    public boolean isNew() {
        return true;
    }
}
