package com.ddsi.logistica.graphql;

import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import com.ddsi.logistica.errors.CamionConChoferException;
import com.ddsi.logistica.errors.CamionNotFoundException;
import com.ddsi.logistica.errors.CamionYaExistenteException;
import com.ddsi.logistica.errors.DireccionNotFoundException;
import com.ddsi.logistica.errors.EntregaNotFoundException;
import com.ddsi.logistica.errors.FiltroInvalidoException;
import com.ddsi.logistica.errors.JustificacionDeEntregaFallidaVaciaException;
import com.ddsi.logistica.errors.RutaNotFoundException;
import com.ddsi.logistica.errors.TransicionDeEstadoDeEntregaNoValidoException;
import com.ddsi.logistica.errors.RutaNoIniciadaException;
import com.ddsi.logistica.errors.ParadaFueraDeOrdenException;
import com.ddsi.logistica.errors.RutaNoFinalizadaException;
import com.ddsi.logistica.errors.DisponibilidadYaInformadaException;
import com.ddsi.logistica.errors.PlazoDeConfirmacionVencidoException;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;

/**
 * Equivalente GraphQL del {@code ErrorHandler} REST: traduce las excepciones de dominio a errores
 * con un tipo apropiado (en vez del INTERNAL_ERROR genérico). El mensaje es el nombre de la excepción,
 * igual que en {@code ErrorResponse}.
 */
@Component
public class GraphQlExceptionResolver extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        ErrorType tipo = tipoDeError(ex);
        if (tipo == null) return null; // deja el manejo por defecto para lo inesperado

        return GraphqlErrorBuilder.newError(env)
                .errorType(tipo)
                .message(ex.getClass().getSimpleName())
                .build();
    }

    public static ErrorType tipoDeError(Throwable ex) {
        if (ex instanceof CamionNotFoundException
                || ex instanceof EntregaNotFoundException
                || ex instanceof RutaNotFoundException
                || ex instanceof DireccionNotFoundException) {
            return ErrorType.NOT_FOUND;
        }
        if (ex instanceof CamionYaExistenteException
                || ex instanceof CamionConChoferException
                || ex instanceof TransicionDeEstadoDeEntregaNoValidoException
                || ex instanceof JustificacionDeEntregaFallidaVaciaException
                || ex instanceof FiltroInvalidoException
                || ex instanceof RutaNoIniciadaException
                || ex instanceof ParadaFueraDeOrdenException
                || ex instanceof RutaNoFinalizadaException
                || ex instanceof DisponibilidadYaInformadaException
                || ex instanceof PlazoDeConfirmacionVencidoException) {
            return ErrorType.BAD_REQUEST;
        }
        return null;
    }
}
