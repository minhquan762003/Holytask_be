package com.mq76.holyTask_be.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "parishioner_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class ParishionerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String fullName;
    private Date dateOfBirth;
    private String address;

    @ManyToOne
    @JoinColumn(name = "parish_group_id")
    private ParishGroup parishGroup;

    @Column(name = "phone_number")
    private String phoneNumber;

    @ManyToOne
    @JoinColumn(name = "sub_parish_id")
    private SubParish subParish;

    @Column(name = "updated_user")
    private String updatedUser;

    @Column(name = "created_user")
    private String createdUser;

    @Column(name = "img_url")
    private String imgUrl;

    @Column(name = "view_date")
    private Date viewDate;

    @CreationTimestamp
    private Date createdAt;

    @UpdateTimestamp
    private Date updatedAt;

    /** Không serialize: tránh vòng lặp JSON; dùng API /api/sacrament để lấy sổ bí tích. */
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "parishioner")
    private List<SacramentRecord> sacramentRecords;
}
