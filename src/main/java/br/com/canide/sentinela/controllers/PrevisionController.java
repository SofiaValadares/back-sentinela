package br.com.canide.sentinela.controllers;

import br.com.canide.sentinela.dtos.PrevisionRequestDTO;
import br.com.canide.sentinela.services.PrevisionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/sentinela/api/prevision")
public class PrevisionController {
    private final PrevisionService previsionService;

    public PrevisionController(PrevisionService previsionService) {
        this.previsionService = previsionService;
    }

    @PostMapping()
    public ResponseEntity<String> prevision(
            @RequestBody @Valid PrevisionRequestDTO requestDTO,
            Locale locale
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(previsionService.newPrevision(requestDTO));
    }
}

/*
* @PostMapping()
    public ResponseEntity<PokemonResponseDto> savePokemon(@RequestBody @Valid PokemonRecordDto pokemonRecordDto, Locale locale) {
        var pokemonModel = new PokemonModel();
        BeanUtils.copyProperties(pokemonRecordDto, pokemonModel);

        GenerationModel generationModel = generationService.getOneGenerationByNumber(pokemonRecordDto.generation(), locale);

        pokemonModel.setGeneration(generationModel);
        PokemonModel savePokemon = pokemonService.savePokemon(pokemonModel, locale);

        return ResponseEntity.status(HttpStatus.CREATED).body(mapToPokemonResponseDto(savePokemon));
    }*/
