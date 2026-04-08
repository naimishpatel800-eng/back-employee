        package com.example.demo.model;

        import com.fasterxml.jackson.annotation.JsonIgnore;
        import jakarta.persistence.*;
        import lombok.Getter;
        import lombok.Setter;
        import org.hibernate.annotations.SQLDelete;

        import java.util.List;

        @Entity
        @Getter
        @Setter
        @SQLDelete(sql = "UPDATE department SET is_active = false WHERE id = ?")
        public class Department {

            @Id
            @GeneratedValue(strategy = GenerationType.IDENTITY)
            private Long id;

            private String deptName;



            @Column(name = "is_active", nullable = false)
            private boolean active = true;


            @JsonIgnore
            @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
            private List<Employee> employees;


        }
