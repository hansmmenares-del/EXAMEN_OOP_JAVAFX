package cl.laboratoriodental.model.constants;

/**
* Estados operacionales permitidos para un trabajo dental.
* <p>
* Estados posibles:
* - RETIRADO
* - RECIBIDO
* - REGISTRADO
* - EN_PROCESO
* - TERMINADO
* - EN_SECRETARIA
* - EN_DESPACHO
* - ENTREGADO
**/
public enum EstadoTrabajo
{
    RETIRADO,
    RECIBIDO,
    REGISTRADO,
    EN_PROCESO,
    TERMINADO,
    EN_SECRETARIA,
    EN_DESPACHO,
    ENTREGADO;

    /**
    * Obtiene proximo estado de un trabajo dental, siguiendo la secuencia de
    * valores definidios.
    * @return EstadoTrabajo:
    * <p>
    * - null (Si el estado actual es 'ENTREGADO')
    * - RETIRADO
    * - RECIBIDO
    * - REGISTRADO
    * - EN_PROCESO
    * - TERMINADO
    * - EN_SECRETARIA
    * - EN_DESPACHO
    * - ENTREGADO
    **/
    public EstadoTrabajo siguiente()
    {
        int siguiente = ordinal() + 1;
        if (siguiente < values().length) {
            return values()[siguiente];
        } else {
            return null;
        }
    }
}
