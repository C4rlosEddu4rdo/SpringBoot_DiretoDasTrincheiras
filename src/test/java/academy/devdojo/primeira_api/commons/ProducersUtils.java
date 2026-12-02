package academy.devdojo.primeira_api.commons;

import academy.devdojo.primeira_api.domain.Producer;
import org.springframework.stereotype.Component;

import javax.swing.text.DateFormatter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProducersUtils {
    public List<Producer> newListProducers() {
        var DateTime = "2026-12-02T18:50:25.879175";
        var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS");
        var dateTime = LocalDateTime.parse(DateTime, formatter);
        return new ArrayList<>(List.of(Producer.builder().id(1L).name("Dexter").createdAt(dateTime).build(),
                (Producer.builder().id(2L).name("Dark").createdAt(dateTime).build())));
    }
    public Producer newProducerSave(){
        var DateTime = "2026-12-02T18:50:25.879175";
        var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS");
        var dateTime = LocalDateTime.parse(DateTime, formatter);
        return Producer.builder().id(99L).name("Nappa").createdAt(dateTime).build();
    }

}
