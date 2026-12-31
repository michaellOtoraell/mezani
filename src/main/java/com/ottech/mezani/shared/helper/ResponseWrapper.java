package com.ottech.mezani.shared.helper;

import com.ottech.mezani.shared.dto.ApiResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@RestControllerAdvice(annotations = RestController.class)
public class ResponseWrapper implements ResponseBodyAdvice<Object> {
  public boolean supports(MethodParameter type, Class<? extends HttpMessageConverter<?>> converter) { return true; }

  public Object beforeBodyWrite(Object body, MethodParameter type, MediaType media,
      Class<? extends HttpMessageConverter<?>> converter, ServerHttpRequest req, ServerHttpResponse res) {
    return body instanceof ApiResponse || body instanceof byte[] ? body : new ApiResponse<>(true, "OK", body);
  }
}
