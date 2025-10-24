// java
package br.com.canide.sentinela.services;

import br.com.canide.sentinela.dtos.PrevisionRequestDTO;
import br.com.canide.sentinela.globals.maps.GeocodingService;
import br.com.canide.sentinela.models.PrevisionModel;
import br.com.canide.sentinela.config.ml.PrevisionOnnxService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;

@Service
public class PrevisionServiceImpl implements PrevisionService {

    private static final Logger log = LoggerFactory.getLogger(PrevisionServiceImpl.class);
    private static final Logger userLog = LoggerFactory.getLogger("user.calls");

    private final GeocodingService stateMapper;
    private final PrevisionOnnxService previsionOnnxService;

    public PrevisionServiceImpl(PrevisionOnnxService previsionOnnxService) {
        this.previsionOnnxService = previsionOnnxService;
        try {
            InputStream geoJsonStream = getClass().getClassLoader().getResourceAsStream("maps/caatinga.geojson");
            this.stateMapper = new GeocodingService(geoJsonStream);
        } catch (Exception e) {
            throw new RuntimeException("Falha crítica ao inicializar o serviço de geocodificação.", e);
        }
    }

    @Override
    public String newPrevision(PrevisionRequestDTO dto) {
        String state = stateMapper.getStateByCoordinate(dto.latitude(), dto.longitude());

        PrevisionModel previsionModel = new PrevisionModel();
        previsionModel.setLatitude(dto.latitude());
        previsionModel.setLongitude(dto.longitude());
        previsionModel.setState(state);
        previsionModel.setNumberDaysNoRain(dto.numberDaysNoRain());
        previsionModel.setDate(dto.date() != null ? dto.date() : LocalDateTime.now());

        try {
            return previsionOnnxService.predict(previsionModel);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao executar predição", e);
        }
    }
}