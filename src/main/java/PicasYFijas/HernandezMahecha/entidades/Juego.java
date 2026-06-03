package PicasYFijas.HernandezMahecha.entidades;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "juegos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Juego {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator ="SEQ_JUEGOS" )
    @SequenceGenerator(name = "SEQ_JUEGOS", sequenceName = "SEQ_JUEGOS", allocationSize = 1)
    @Column(name = "JUG_CODIGO", nullable = false)
    private long id;

    @Column(name = "JUG_INTENTOS", nullable = false)
    private int intentos;

    @Column(name = "JUG_TIEMPO", nullable = false)
    private long tiempo;

    @Column(name = "JUG_GANO", nullable = false)
    private boolean gano;

    @Column(name = "JUG_PLAYEDAT", nullable = false)
    private LocalDateTime playedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USU_CODIGO", nullable = false)
    @ToString.Exclude
    private Usuario usuario;

    public Juego(int intentos, long tiempo, boolean gano , Usuario usuario) {
        this.intentos  = intentos;
        this.tiempo = tiempo;
        this.gano     = gano ;
        this.usuario      = usuario;
        this.playedAt  = LocalDateTime.now();
    }

}
