package cl.laboratoriodental.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import cl.laboratoriodental.model.constants.TipoMaterial;
import cl.laboratoriodental.model.interfaces.ResponsableTraslado;

/** Trabajo de prótesis fija: $30.000 más unidades por valor unitario del material. */
public class ProtesisFija extends TrabajoDental
{
    private final int cantidadUnidades;
    private final TipoMaterial material;
    private final BigDecimal valorUnitario;
    public static final String TIPO = "Prótesis fija";
    private static final BigDecimal PRECIO_BASE = new BigDecimal("30000");

    public ProtesisFija(
        String codigo,
        Paciente paciente,
        ClinicaDental clinica,
        Dentista dentista,
        String descripcion,
        String indicacionesEspeciales,
        LocalDateTime fechaRetiro,
        ResponsableTraslado responsableRetiro,
        TipoMaterial material,
        int cantidadUnidades,
        BigDecimal valorUnitario)
    {
        super(
            codigo,
            paciente,
            clinica,
            dentista,
            descripcion,
            indicacionesEspeciales,
            fechaRetiro,
            responsableRetiro
        );
        
        if (material == null) {
            throw new IllegalArgumentException("El material es obligatorio.");
        }

        if (cantidadUnidades < 1 || cantidadUnidades > 14) {
            throw new IllegalArgumentException("La cantidad de unidades debe estar entre 1 y 14.");
        }
        
        validarValor(valorUnitario);
        this.cantidadUnidades = cantidadUnidades;
        this.valorUnitario = valorUnitario;
        this.material = material;
    }

    // GETTERS
    @Override public String getTipo()
    {
        return TIPO;
    }
    
    public TipoMaterial getMaterial()
    {
        return material;
    }

    @Override public int getCantidad()
    {
        return cantidadUnidades;
    }

    public BigDecimal getValorUnitario()
    {
        return valorUnitario;
    }

    @Override public BigDecimal calcularPrecio()
    {
        return PRECIO_BASE.add(valorUnitario.multiply(BigDecimal.valueOf(cantidadUnidades)));
    }

    private static void validarValor(BigDecimal valor)
    {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("El valor unitario debe ser mayor o igual a cero.");
        }
    }
}
