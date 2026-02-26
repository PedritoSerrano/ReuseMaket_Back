package com.salesianostriana.dam.reusemarket.files.storage;

import com.salesianostriana.dam.reusemarket.files.shared.model.FileMetaData;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    void init();
    FileMetaData store (MultipartFile file);
    Resource loadAsResource (String id);
    void deleteFile (String filename);

}
