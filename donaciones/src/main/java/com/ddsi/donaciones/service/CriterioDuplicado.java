package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donante.Donante;

public interface CriterioDuplicado {

    boolean sonPosibleDuplicado(Donante existente, Donante candidato);
}
