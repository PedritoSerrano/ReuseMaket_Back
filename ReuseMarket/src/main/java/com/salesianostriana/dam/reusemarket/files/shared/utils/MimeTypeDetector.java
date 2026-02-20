package com.salesianostriana.dam.reusemarket.files.shared.utils;

import org.springframework.core.io.Resource;

public interface MimeTypeDetector {

    String getMimeType(Resource resource);

}
