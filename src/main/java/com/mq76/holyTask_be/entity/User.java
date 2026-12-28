package com.mq76.holyTask_be.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mq76.holyTask_be.enums.Role;
import jakarta.persistence.*;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Chỉ nhận vào (đăng ký), không bao giờ trả ra JSON. */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role;

    /** Phạm vi của Giám mục / Tổng đại diện (giáo phận được giao). */
    @ManyToOne
    @JoinColumn(name = "diocese_id")
    private Diocese diocese;

    /** Phạm vi của Linh mục quản hạt (giáo hạt được giao). */
    @ManyToOne
    @JoinColumn(name = "deanery_id")
    private Deanery deanery;

    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    private Boolean isActive;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "updated_user")
    private String updatedUser;

    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;
}
