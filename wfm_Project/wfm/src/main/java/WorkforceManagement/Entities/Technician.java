package WorkforceManagement.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "technicians_SZ")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "technician_seq")
    @SequenceGenerator(
            name = "technician_seq",
            sequenceName = "TECHNICIAN_SEQ",
            allocationSize = 1
    )
    private Long id;

    @Column(name = "NAME", nullable = false)
    private String name;
}