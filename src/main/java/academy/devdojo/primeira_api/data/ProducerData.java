package academy.devdojo.primeira_api.data;

import academy.devdojo.primeira_api.domain.Producer;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProducerData {
    private static final List<Producer> PRODUCERS = new ArrayList<>();
    static {
        PRODUCERS.addAll(List.of(Producer.builder().id(1L).name("Dexter").createdAt(LocalDateTime.now()).build(),
                (Producer.builder().id(2L).name("Dark").createdAt(LocalDateTime.now()).build())));
    }
    public List<Producer> getProducers() {
        return PRODUCERS;
    }
}
