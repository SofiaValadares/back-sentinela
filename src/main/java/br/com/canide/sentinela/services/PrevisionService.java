package br.com.canide.sentinela.services;

import br.com.canide.sentinela.dtos.PrevisionRequestDTO;

public interface PrevisionService {
    String newPrevision(PrevisionRequestDTO previsionRequestDTO);
}
