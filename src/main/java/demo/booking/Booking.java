package demo.booking;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "unique_studio_slot", columnNames = "slot"))
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String purpose;
    @Column(nullable = false)
    private LocalDateTime slot;

    protected Booking() {}

    Booking(String purpose, LocalDateTime slot) {
        this.purpose = purpose.strip();
        this.slot = slot;
    }

    public Long getId() { return id; }
    public String getPurpose() { return purpose; }
    public LocalDateTime getSlot() { return slot; }
}
