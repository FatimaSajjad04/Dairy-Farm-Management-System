package com.dfms.dairy_farm_management_system.models;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public abstract class BaseModelClass {
    private Timestamp created_at;
    private Timestamp updated_at;
    public void setCreatedAt(Timestamp created_at) {
        this.created_at = created_at;
    }
    public void setUpdatedAt(Timestamp updated_at) {
        this.updated_at = updated_at;
    }
    public Timestamp getCreatedAt() {
        return created_at;
    }
    public Timestamp getUpdatedAt() {
        return updated_at;
    }
    public BaseModelClass() {
        // Methods available in BaseModelClass
        setCreatedAt(java.sql.Timestamp.valueOf(LocalDateTime.now()));
        setUpdatedAt(java.sql.Timestamp.valueOf(LocalDateTime.now()));
    }

}

