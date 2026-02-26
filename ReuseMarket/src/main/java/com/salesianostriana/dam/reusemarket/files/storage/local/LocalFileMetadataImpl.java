package com.salesianostriana.dam.reusemarket.files.storage.local;

import com.salesianostriana.dam.reusemarket.files.shared.model.AbstractFileMetadata;
import com.salesianostriana.dam.reusemarket.files.shared.model.FileMetaData;
import lombok.experimental.SuperBuilder;

@SuperBuilder
public class LocalFileMetadataImpl extends AbstractFileMetadata {
    public static FileMetaData of (String filename){
        return LocalFileMetadataImpl.builder()
                .id(filename)
                .filename(filename)
                .build();
    }

    @Override
    public String getDeleteUrl() {
        return "";
    }

    @Override
    public void setDeletedId(String deletedId) {

    }
}
