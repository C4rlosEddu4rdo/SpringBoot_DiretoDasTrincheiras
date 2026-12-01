package academy.devdojo.primeira_api.repository;

import academy.devdojo.primeira_api.config.ConnectionConfiguration;
import academy.devdojo.primeira_api.data.ProducerData;
import academy.devdojo.primeira_api.domain.Hero;
import academy.devdojo.primeira_api.domain.Producer;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Log4j2
public class ProducerRepository {
    //@Qualifier(value ="connection2")
    private final ConnectionConfiguration configuration;
    private final ProducerData producerData;

    public List<Producer> listAll() {
        return producerData.getProducers();
    }

    public Optional<Producer> findById(Long id) {
        return producerData.getProducers().stream().filter(Producer -> Producer.getId().equals(id)).findFirst();
    }

    public List<Producer> findByName(String name) {
        log.debug(configuration);
        return producerData.getProducers().stream().filter(p -> p.getName().equalsIgnoreCase(name)).toList();
    }

    public Producer save(Producer producer) {
        var producerID = producerData.getProducers().stream().mapToLong(Producer::getId).max().orElse(0L) + 1;
        producer.setId(producerID);
        producerData.getProducers().add(producer);
        return producer;
    }

    public void delete(Producer producer) {
        producerData.getProducers().remove(producer);

    }

    public void update(Producer producer) {
        List<Producer> producers = producerData.getProducers();
        producers.stream().filter(h -> h.getId().equals(producer.getId())).findFirst().ifPresent(existingHero -> producers.set(producers.indexOf(existingHero), producer));
    }
}

