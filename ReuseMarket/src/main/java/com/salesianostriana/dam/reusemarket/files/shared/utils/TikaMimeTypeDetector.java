package com.salesianostriana.dam.reusemarket.files.shared.utils;

import com.salesianostriana.dam.reusemarket.files.shared.exception.StorageException;
import com.salesianostriana.dam.reusemarket.files.shared.utils.MimeTypeDetector;
import org.apache.tika.Tika;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URLConnection;

@Component
public class TikaMimeTypeDetector implements MimeTypeDetector {

    private final Tika tika;

    public TikaMimeTypeDetector() {
        tika = new Tika();
    }


    @Override
    public String getMimeType(Resource resource) {
        try {
            if (resource.isFile()) {
                return tika.detect(resource.getFile());
            }
            String filename = resource.getFilename();
            if (StringUtils.hasText(filename)) {
                String guessed = URLConnection.guessContentTypeFromName(filename);
                if (StringUtils.hasText(guessed)) return guessed;
            }
            return "application/octet-stream";
        } catch (IOException e) {
            throw new StorageException(e.getMessage());
        }
    }
}
