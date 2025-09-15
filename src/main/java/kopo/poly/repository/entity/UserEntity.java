package kopo.poly.repository.entity;

import lombok.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;


@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "USER")
@DynamicInsert
@DynamicUpdate
@Builder
@Entity
public class UserEntity {

    @Id
    @Column(name = "ID", nullable = false)
    private String id;

    @NonNull
    @Column(name = "EMAIL", nullable = false, length = 500)
    private String email;

    @NonNull
    @Column(name = "PW", nullable = false, length = 500)
    private String pw;

    @NonNull
    @Column(name = "NAME", nullable = false)
    private String name;

    @NonNull
    @Column(name = "NICKNAME", nullable = false)
    private String nickName;

    @NonNull
    @Column(name = "ADDR1", nullable = false, length = 500)
    private String addr1;

    @NonNull
    @Column(name = "ADDR2", nullable = false, length = 500)
    private String addr2;

    @Column(name = "DELYN", length = 1)
    private String delYn;

}
