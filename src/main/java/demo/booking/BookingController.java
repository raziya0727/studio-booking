package demo.booking;

import java.time.LocalDateTime;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/bookings")
class BookingController {
    private final Bookings bookings;

    BookingController(Bookings bookings) { this.bookings = bookings; }

    record Request(@NotBlank @Size(max = 80) String purpose,
                   @NotNull LocalDateTime slot) {}

    @GetMapping
    List<Booking> schedule() {
        return bookings.findAll(Sort.by("slot"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Booking reserve(@Valid @RequestBody Request request) {
        var slot = request.slot();
        if (slot.getMinute() != 0 || slot.getSecond() != 0 || slot.getNano() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a whole-hour slot.");
        }
        try {
            return bookings.saveAndFlush(new Booking(request.purpose(), slot));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This slot is already booked.");
        }
    }
}
