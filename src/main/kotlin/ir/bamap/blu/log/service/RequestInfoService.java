package ir.bamap.blu.log.service;

import ir.bamap.blu.log.model.RequestInfo;

public interface RequestInfoService {

    String getId();

    String getUri();

    String getMethod();

    RequestInfo getRequestInfo();
}
