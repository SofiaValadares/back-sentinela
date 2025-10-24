package br.com.canide.sentinela.globals.maps;

import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.geojson.feature.FeatureJSON;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.opengis.feature.simple.SimpleFeature;

import java.io.InputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Serviço de geocodificação offline que lê um arquivo GeoJSON e determina
 * a qual estado uma coordenada pertence.
 *
 * Esta é a abordagem padrão e recomendada usando a biblioteca GeoTools.
 */
public class GeocodingService {

    private final GeometryFactory geometryFactory = new GeometryFactory();
    private final Map<String, Geometry> stateGeometries; // Guarda as "formas" dos estados na memória

    /**
     * Construtor que lê e processa o arquivo GeoJSON.
     * Isso é feito apenas uma vez, quando a aplicação inicia.
     *
     * @param geoJsonStream O arquivo GeoJSON.
     * @throws IOException Se houver um erro ao ler o arquivo.
     */
    public GeocodingService(InputStream geoJsonStream) throws IOException {
        if (geoJsonStream == null) {
            throw new IOException("Arquivo GeoJSON não foi encontrado.");
        }

        this.stateGeometries = new HashMap<>();
        FeatureJSON featureJSON = new FeatureJSON();

        // Lê o arquivo e o transforma em uma coleção de "Features" (nossos estados)
        SimpleFeatureCollection featureCollection = (SimpleFeatureCollection) featureJSON.readFeatureCollection(geoJsonStream);

        // Passa por cada estado na coleção
        try (SimpleFeatureIterator iterator = featureCollection.features()) {
            while (iterator.hasNext()) {
                SimpleFeature feature = iterator.next();
                String stateName = (String) feature.getAttribute("name");
                Geometry stateGeometry = (Geometry) feature.getDefaultGeometry();

                // Guarda o nome e a forma de cada estado no nosso "mapa"
                if (stateName != null && stateGeometry != null) {
                    this.stateGeometries.put(stateName, stateGeometry);
                }
            }
        }
    }

    /**
     * Encontra o nome do estado que contém a coordenada geográfica fornecida.
     *
     * @param latitude  A latitude do ponto.
     * @param longitude A longitude do ponto.
     * @return O nome do estado, ou null se a coordenada não pertencer a nenhum estado.
     */
    public String getStateByCoordinate(double latitude, double longitude) {
        // Cria um objeto "Ponto" a partir da lat/lon
        // Lembre-se que a ordem é (longitude, latitude)
        Point point = geometryFactory.createPoint(new Coordinate(longitude, latitude));

        // Procura em qual "forma" de estado o ponto se encaixa
        for (Map.Entry<String, Geometry> entry : stateGeometries.entrySet()) {
            // Usa .covers() para verificar se o polígono do estado "cobre" o ponto.
            // Isso funciona para pontos no interior e na fronteira.
            if (entry.getValue().covers(point)) {
                return entry.getKey(); // Retorna o nome do estado
            }
        }

        return null; // Se não encontrou em nenhum estado, retorna null
    }
}