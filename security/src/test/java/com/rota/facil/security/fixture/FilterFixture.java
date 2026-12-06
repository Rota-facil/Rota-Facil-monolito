package com.rota.facil.security.fixture;

import org.springframework.mock.web.MockHttpServletRequest;
public final class FilterFixture {
 private FilterFixture() {}
 public static MockHttpServletRequest request(String header, String value) {
  var request = new MockHttpServletRequest();
  request.addHeader(header,value); return request;
 }
 public static MockHttpServletRequest path(String method,String path) {
  var request = new MockHttpServletRequest(method,path); request.setServletPath(path); return request;
 }
}
