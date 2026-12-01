package academy.devdojo.primeira_api.commons;

import academy.devdojo.primeira_api.domain.Producer;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProducersUtils {
    public List<Producer> newListProducers() {
        return new ArrayList<>(List.of(Producer.builder().id(1L).name("Dexter").createdAt(LocalDateTime.now()).build(),
                (Producer.builder().id(2L).name("Dark").createdAt(LocalDateTime.now()).build())));
    }
    public Producer newProducerSave(){
        return Producer.builder().id(99L).name("Nappa").createdAt(LocalDateTime.now()).build();
    }

}
