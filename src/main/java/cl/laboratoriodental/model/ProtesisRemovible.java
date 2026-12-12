package cl.laboratoriodental.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import cl.laboratoriodental.model.constants.TipoEstructura;
import cl.laboratoriodental.model.interfaces.ResponsableTraslado;

/** Trabajo de prótesis removible: $35.000 más piezas por valor unitario de la estructura. */
public class ProtesisRemovible extends TrabajoDental
{
    private final int cantidadPiezas;
    private final BigDecimal valorUnitario;
    private final TipoEstructura estructura;
    public static final String TIPO = "Prótesis removible";
    private static final BigDecimal PRECIO_BASE = new BigDecimal("35000");

    public ProtesisRemovible(
        String codigo,
        Paciente paciente,
        ClinicaDental clinica,
        Dentista dentista,
        String descripcion,
        String indicacionesEspeciales,
        LocalDateTime fechaRetiro,
        ResponsableTraslado responsableRetiro,
        TipoEstructura estructura,
        int cantidadPiezas,
        BigDecimal valorUnitario)
    {
        super(codigo,
            paciente,
            clinica,
            dentista,
            descripcion,
            indicacionesEspeciales,
            fechaRetiro,
            responsableRetiro
        );

        if (estructura == null) {
            throw new IllegalArgumentException("La estructura es obligatoria.");
        }

        if (cantidadPiezas < 1 || cantidadPiezas > 14) {
            throw new IllegalArgumentException("La cantidad de piezas debe estar entre 1 y 14.");
        }

        if (valorUnitario == null || valorUnitario.signum() < 0) {
            throw new IllegalArgumentException("El valor unitario debe ser mayor o igual a cero.");
        }

        this.estructura = estructura;
        this.valorUnitario = valorUnitario;
        this.cantidadPiezas = cantidadPiezas;
    }

    // GETTERS
    
    @Override public String getTipo()
    {
        return TIPO;
    }

    @Override public int getCantidad()
    {
        return cantidadPiezas;
    }
    
    public BigDecimal getValorUnitario()
    {
        return valorUnitario;
    }

    public TipoEstructura getEstructura()
    {
        return estructura;
    }

    @Override public BigDecimal calcularPrecio()
    {
        return PRECIO_BASE.add(valorUnitario.multiply(BigDecimal.valueOf(cantidadPiezas)));
    }
}
