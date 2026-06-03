package PicasYFijas.HernandezMahecha.entidades;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator ="SEQ_USUARIOS" )
    @SequenceGenerator(name = "SEQ_USUARIOS", sequenceName = "SEQ_USUARIOS", allocationSize = 1)
    @Column(name = "USU_CODIGO", nullable = false)
    private long id;

    @Column(name = "USU_USERNAME", nullable = false)
    private String username;

    @Column(name = "USU_CONTRASEÑA", nullable = false)
    private String contraseña;


    @Column(name = "USU_AVATAR", nullable = false)
    private String avatar;

    @OneToMany(mappedBy = "usuario", cascade =CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Juego> juegos;

}
