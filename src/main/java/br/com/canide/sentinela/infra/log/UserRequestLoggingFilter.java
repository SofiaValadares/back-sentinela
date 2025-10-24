package br.com.canide.sentinela.infra.log;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class UserRequestLoggingFilter implements Filter {

    private static final Logger userLog = LoggerFactory.getLogger("user.calls");
    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(req);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(res);

        long start = System.currentTimeMillis();
        chain.doFilter(wrappedRequest, wrappedResponse);
        long duration = System.currentTimeMillis() - start;

        String path = req.getRequestURI();

        if (path.startsWith("/sentinela/api/")) {
            String requestBody = readBody(wrappedRequest);
            String responseBody = readBody(wrappedResponse);

            requestBody = maskSensitiveData(requestBody);
            responseBody = maskSensitiveData(responseBody);

            // pretty-print se for JSON; senão, mantém como texto cru
            String prettyReq = toPrettyOrRaw(requestBody);
            String prettyRes = toPrettyOrRaw(responseBody);

            // ⚠️ formato igual ao seu exemplo (sem espaço entre 'Z' e 'method')
            userLog.info(
                    "user_call timestamp={}method={} path={} status={} duration_ms={} requestBody=\n{}\n responseBody={}",
                    Instant.now(), req.getMethod(), path, res.getStatus(), duration, prettyReq, prettyRes
            );
        }

        wrappedResponse.copyBodyToResponse();
    }

    private String readBody(ContentCachingRequestWrapper request) {
        byte[] buf = request.getContentAsByteArray();
        return buf.length > 0 ? new String(buf, StandardCharsets.UTF_8) : "";
    }

    private String readBody(ContentCachingResponseWrapper response) {
        byte[] buf = response.getContentAsByteArray();
        return buf.length > 0 ? new String(buf, StandardCharsets.UTF_8) : "";
    }

    private String toPrettyOrRaw(String body) {
        if (body == null || body.isBlank()) return "";
        try {
            JsonNode node = mapper.readTree(body);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (Exception ignore) {
            return body; // não é JSON -> retorna como veio
        }
    }

    private String maskSensitiveData(String body) {
        if (body == null) return "";
        body = body.replaceAll("(?i)\"password\"\\s*:\\s*\"[^\"]+\"", "\"password\":\"***\"");
        body = body.replaceAll("(?i)\"token\"\\s*:\\s*\"[^\"]+\"", "\"token\":\"***\"");
        body = body.replaceAll("(?i)\"cpf\"\\s*:\\s*\"[^\"]+\"", "\"cpf\":\"***\"");
        return body;
    }
}
