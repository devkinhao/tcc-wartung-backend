package com.engenhariamaas.wartung.domain.userDocument;

import com.engenhariamaas.wartung.domain.document.Document;
import com.engenhariamaas.wartung.domain.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "USUARIO_DOCUMENTO")
@Getter
@Setter
@NoArgsConstructor
public class UserDocument extends Document {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_USUARIO", nullable = false)
    private User user;
}
