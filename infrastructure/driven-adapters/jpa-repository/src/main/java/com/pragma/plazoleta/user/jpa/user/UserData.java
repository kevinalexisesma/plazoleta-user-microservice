package com.pragma.plazoleta.user.jpa.user;

import com.pragma.plazoleta.user.jpa.role.RoleData;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String name;

    @Column(name = "apellido", nullable = false, length = 100)
    private String lastName;

    @Column(name = "numero_documento", nullable = false, unique = true, length = 20)
    private String identityDocument;

    @Column(name = "celular", nullable = false, length = 13)
    private String cellPhone;

    @Column(name = "fecha_nacimiento")
    private LocalDate birthDate;

    @Column(name = "correo", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "clave", nullable = false, length = 100)
    private String password;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_rol", nullable = false)
    private RoleData role;

    @Column(name = "id_restaurante")
    private Long restaurantId;
}
