package com.example.onlyoffice.sb2.version;

import java.util.List;

public interface DocumentVersionService {

    void saveVersion(DocumentVersionInfo versionInfo);

    List<DocumentVersionInfo> listVersions(String documentKey);
}
