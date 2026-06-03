package PicasYFijas.HernandezMahecha.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString

public class JuegoDto implements Serializable {
    private long id;
    @NotBlank(message = "La cantidad de intentos son obligatorios")
    private int intentos;
    @NotBlank(message = "La cantidad de tiempo es obligatorios")
    private long tiempo;

}
