package com.salesianostriana.dam.reusemarket.files.shared.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class AbstractFileMetadata implements FileMetaData {

    protected String id;
    protected String filename;
    protected String URL;
    protected String deleteId;
    protected String deleteURL;

}