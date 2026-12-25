package  com.findoc.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="users")
@Getter
@Setter
@NoArgsConstructor
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false,unique = true)
    private String email;

    @Column(nullable = false)
    private String password_hash;

    @Column(nullable = false)
    private boolean isVerified = false;


    private String otpCode;
    private LocalDateTime otpExpiry;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private int otpAttempts = 0;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private int otpSendCount = 0;


    private boolean enabled = true;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;
    @PrePersist
    protected  void onCreate(){

        this.createdAt = LocalDateTime.now();
    }
}




