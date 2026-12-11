package com.sagun.ecommerce_backend.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import jakarta.persistence.Version;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;


import java.time.Instant;
import java.util.Objects;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", updatable = false,nullable = false)
    @CreatedDate
    private Instant createdAt;

    @Column(name = "updated_at",nullable = false,updatable = false)
    @LastModifiedDate
    private Instant updateAt;

    @Version
    private Long version;

    @Override
    public final boolean equals(Object o){
        if(this==o) return true;
        if((o==null) || Hibernate.getClass(this)!=Hibernate.getClass(o)) {
            return  false;
        }
        BaseEntity that = (BaseEntity) o;
        return id != null && Objects.equals(id,that.getId());
    }

    @Override
    public int hashCode(){
        return Hibernate.getClass(this).hashCode();
    }

}
