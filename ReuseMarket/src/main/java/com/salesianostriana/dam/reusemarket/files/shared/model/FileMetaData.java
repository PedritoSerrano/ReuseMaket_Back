package com.salesianostriana.dam.reusemarket.files.shared.model;

public interface FileMetaData {


    String getFilename();
    String getURL();
    String getDeleteId();
    String getDeleteUrl();
    String getId();
    void setFilename(String filename);
    void setURL(String url);
    void setDeletedId(String deletedId);
    void setDeleteURL(String deleteURL);
    void setId(String id);
}
