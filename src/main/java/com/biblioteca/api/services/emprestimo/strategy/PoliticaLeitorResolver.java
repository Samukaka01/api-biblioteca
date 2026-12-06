package com.biblioteca.api.services.emprestimo.strategy;

import com.biblioteca.api.models.leitor.TipoLeitor;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PoliticaLeitorResolver {

    private final Map<TipoLeitor, PoliticaLeitorStrategy> estrategias;

    public PoliticaLeitorResolver(List<PoliticaLeitorStrategy> listaEstrategias) {
        this.estrategias = listaEstrategias.stream()
                .collect(Collectors.toMap(
                        PoliticaLeitorStrategy::tipoSuportado,
                        Function.identity(),
                        (atual, nova) -> nova,
                        () -> new EnumMap<>(TipoLeitor.class)
                ));
    }

    public PoliticaLeitorStrategy resolver(TipoLeitor tipo) {
        return Optional.ofNullable(estrategias.get(tipo))
                .orElseThrow(() -> new IllegalStateException(
                        "Política não configurada para o tipo de leitor: " + tipo
                ));
    }
}