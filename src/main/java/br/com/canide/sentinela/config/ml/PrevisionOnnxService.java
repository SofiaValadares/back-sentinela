
package br.com.canide.sentinela.config.ml;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OnnxValue;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import br.com.canide.sentinela.models.PrevisionModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class PrevisionOnnxService {

    private final OrtEnvironment env;
    private final OrtSession session;

    public PrevisionOnnxService() throws Exception {
        this.env = OrtEnvironment.getEnvironment();
        this.session = loadModel("models/modelPredict.onnx");
        System.out.println("✅ Modelo ONNX carregado com sucesso.");
    }

    private OrtSession loadModel(String resourcePath) throws Exception {
        var resource = new ClassPathResource(resourcePath);
        if (!resource.exists()) {
            throw new IllegalStateException("Modelo não encontrado no classpath: " + resourcePath);
        }
        Path tmp = Files.createTempFile("prevision_", ".onnx");
        try (InputStream in = resource.getInputStream()) {
            Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
        }
        OrtSession.SessionOptions opts = new OrtSession.SessionOptions();
        opts.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);
        return env.createSession(tmp.toString(), opts);
    }

    /**
     * Retorna "Baixo" ou "Alto" (saída única do ONNX chamada "label")
     */
    public String predict(PrevisionModel req) throws Exception {
        Map<String, OnnxTensor> inputs = new HashMap<>();

        float latitude = req.getLatitude().floatValue();
        float longitude = req.getLongitude().floatValue();
        String estado = req.getState();
        float semChuvaF = req.getNumberDaysNoRain().floatValue();
        float mesF = req.getMonth().floatValue();
        float diaF = req.getDay().floatValue();
        float horaF = req.getHours().floatValue();
        float diaSemanaF = req.getDayOfWeek().floatValue();

        // converte os campos inteiros para long (int64 no ONNX)
        long semChuva = (long) semChuvaF;
        long mes = (long) mesF;
        long dia = (long) diaF;
        long hora = (long) horaF;
        long diaSemana = (long) diaSemanaF;

        for (String name : session.getInputInfo().keySet()) {
            switch (name) {
                case "latitude" -> inputs.put(name, OnnxTensor.createTensor(env, new float[][]{{latitude}}));
                case "longitude" -> inputs.put(name, OnnxTensor.createTensor(env, new float[][]{{longitude}}));
                case "estado" -> inputs.put(name, OnnxTensor.createTensor(env, new String[][]{{estado}}));
                // campos numéricos que o modelo espera como int64
                case "numero_dias_sem_chuva" ->
                        inputs.put(name, OnnxTensor.createTensor(env, new long[][]{{semChuva}}));
                case "mes" -> inputs.put(name, OnnxTensor.createTensor(env, new long[][]{{mes}}));
                case "dia" -> inputs.put(name, OnnxTensor.createTensor(env, new long[][]{{dia}}));
                case "hora" -> inputs.put(name, OnnxTensor.createTensor(env, new long[][]{{hora}}));
                case "dia_semana" -> inputs.put(name, OnnxTensor.createTensor(env, new long[][]{{diaSemana}}));
                default -> System.out.println("⚠ input não reconhecido no ONNX: " + name);
            }
        }

        try {
            try (OrtSession.Result result = session.run(inputs)) {
                Set<String> outNames = session.getOutputInfo().keySet();
                if (outNames.isEmpty()) {
                    throw new IllegalStateException("Nenhuma saída definida no modelo ONNX.");
                }
                String chosenOutput = outNames.contains("label") ? "label" : outNames.iterator().next();
                Optional<OnnxValue> optOutput = result.get(chosenOutput);
                OnnxValue output = optOutput.orElseThrow(() -> new IllegalStateException("Saída esperada não encontrada no resultado: " + chosenOutput));

                if (output == null) {
                    throw new IllegalStateException("Saída esperada não encontrada no resultado: " + chosenOutput);
                }

                if (output instanceof OnnxTensor tensor) {
                    Object val = tensor.getValue(); // esperado: String[][] [1,1] com "Baixo"/"Alto"
                    if (val instanceof String[][] arr2d) return arr2d[0][0];
                    if (val instanceof String[] arr1d) return arr1d[0];
                    throw new IllegalStateException("Formato de saída inesperado: " + tensor.getInfo());
                }
                throw new IllegalStateException("Saída não é tensor: " + output.getInfo());
            }
        } finally {
            // fechar os tensores de entrada para liberar recursos
            for (OnnxTensor t : inputs.values()) {
                if (t != null) {
                    try {
                        t.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }
}