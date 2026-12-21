package demo.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
class BookingWorkflowTest {
    @Autowired MockMvc mvc;

    @Test void reserveAndRejectDoubleBooking() throws Exception {
        String body = "{\"purpose\":\"Guitar rehearsal\",\"slot\":\"2030-06-10T15:00\"}";
        mvc.perform(post("/api/bookings").contentType("application/json").content(body))
            .andExpect(status().isCreated());
        mvc.perform(post("/api/bookings").contentType("application/json").content(body))
            .andExpect(status().isConflict());
        mvc.perform(get("/api/bookings")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].purpose").value("Guitar rehearsal"))
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test void rejectPartialHours() throws Exception {
        mvc.perform(post("/api/bookings").contentType("application/json")
            .content("{\"purpose\":\"Practice\",\"slot\":\"2030-06-10T15:30\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test void serveFrontend() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/app.js")).andExpect(status().isOk());
    }
}
