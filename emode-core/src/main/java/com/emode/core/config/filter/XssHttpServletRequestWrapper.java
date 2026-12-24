package com.emode.core.config.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * XSS 请求包装器：清洗请求参数、请求头以及 JSON 请求体中的字符串值
 *
 * @author zhl
 */
@Slf4j
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    private final ObjectMapper objectMapper;

    private byte[] cleanedBody;

    public XssHttpServletRequestWrapper(HttpServletRequest request, ObjectMapper objectMapper) {
        super(request);
        this.objectMapper = objectMapper;
        cleanJsonBody();
    }

    private void cleanJsonBody() {
        String contentType = getContentType();
        if (StringUtils.isEmpty(contentType) || !StringUtils.containsIgnoreCase(contentType, MediaType.APPLICATION_JSON_VALUE)) {
            return;
        }
        try {
            byte[] rawBody = StreamUtils.copyToByteArray(super.getInputStream());
            this.cleanedBody = rawBody;
            if (rawBody.length == 0) {
                return;
            }
            Charset charset = resolveCharset();
            String rawText = new String(rawBody, charset);
            if (!XssCleanUtil.containsPotentialXss(rawText)) {
                return;
            }
            this.cleanedBody = XssCleanUtil.cleanJson(rawText, objectMapper).getBytes(charset);
        } catch (Exception e) {
            log.warn("XSS 请求体清洗失败，保持原请求体: {}", e.getMessage());
        }
    }

    private Charset resolveCharset() {
        String encoding = getCharacterEncoding();
        if (StringUtils.isNotBlank(encoding)) {
            try {
                return Charset.forName(encoding.trim());
            } catch (IllegalArgumentException ignored) {
                // 编码非法时回退 UTF-8
            }
        }
        return StandardCharsets.UTF_8;
    }

    @Override
    public String getParameter(String name) {
        return XssCleanUtil.clean(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        return cleanValues(super.getParameterValues(name));
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> originMap = super.getParameterMap();
        if (Objects.isNull(originMap) || originMap.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String[]> cleanedMap = new LinkedHashMap<>();
        originMap.forEach((key, values) -> cleanedMap.put(key, cleanValues(values)));
        return Collections.unmodifiableMap(cleanedMap);
    }

    @Override
    public String getHeader(String name) {
        return XssCleanUtil.clean(super.getHeader(name));
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        if (Objects.isNull(cleanedBody)) {
            return super.getInputStream();
        }
        ByteArrayInputStream inputStream = new ByteArrayInputStream(cleanedBody);
        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return inputStream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
                throw new UnsupportedOperationException();
            }

            @Override
            public int read() {
                return inputStream.read();
            }

            @Override
            public int read(byte[] b, int off, int len) {
                return inputStream.read(b, off, len);
            }
        };
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(getInputStream(), resolveCharset()));
    }

    private String[] cleanValues(String[] values) {
        if (Objects.isNull(values)) {
            return null;
        }
        return Arrays.stream(values).map(XssCleanUtil::clean).toArray(String[]::new);
    }
}
