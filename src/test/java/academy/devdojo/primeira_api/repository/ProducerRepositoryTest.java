package academy.devdojo.primeira_api.repository;

import academy.devdojo.primeira_api.commons.ProducersUtils;
import academy.devdojo.primeira_api.data.ProducerData;
import academy.devdojo.primeira_api.domain.Producer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class ProducerRepositoryTest {
    @InjectMocks
    private ProducerRepository producerRepository;
    @Mock
    private ProducerData producerData;
    @InjectMocks
    private ProducersUtils producersUtils;
    private List<Producer> producersList = new ArrayList<>();

    @BeforeEach
    void init() {
        producersList = producersUtils.newListProducers();
    }

    @Test
    void listAll_ReturnAllProducers_WhenSuccessful() {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var producers = producerRepository.listAll();
        Assertions.assertThat(producers).isNotNull().hasSize(producersList.size());
    }

    @Test
    void findById_ReturnListOnlyOneProducer_WhenSuccessful() {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var expectedProducer = producersList.getFirst();
        var producers = producerRepository.findById(expectedProducer.getId());
        Assertions.assertThat(producers).isPresent().contains(expectedProducer);
    }
    @Test
    void findById_ReturnEmptyListProducer_WhenProducerIsNotFound() {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var producers = producerRepository.findById(999L);
        Assertions.assertThat(producers).isEmpty();
    }

    @Test
    void findByName_ReturnListOneOrMoreProducer_WhenSuccessful() {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var expectedProducer = producersList.getFirst();
        List<Producer> listOneOrMoreNameProducer = producersList.stream()
                .filter(p -> p.getName().equalsIgnoreCase(expectedProducer.getName())).toList();
        var listName = producerRepository.findByName(expectedProducer.getName());
        Assertions.assertThat(listName).isNotNull().hasSameElementsAs(listOneOrMoreNameProducer);

    }

    @Test
    void findByName_ReturnEmptyListProducer_WhenArgumentIsNull() {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var listNameEmpty = producerRepository.findByName(null);
        Assertions.assertThat(listNameEmpty).isNotNull().isEmpty();

    }

    @Test
    void save_CreatedProducer_WhenSuccessful() {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var listInitial =  producersList.size();
        Producer producer = producersUtils.newProducerSave();
        Producer producerSave = producerRepository.save(producer);
        Assertions.assertThat(producerSave).isNotNull().isEqualTo(producer);
        var producerId = producerRepository.findById(producer.getId());
        Assertions.assertThat(producerId).isPresent().contains(producer);
        Assertions.assertThat(producersList).hasSize(listInitial + 1);
    }

    @Test
    void delete_RemovedProducer_WhenSuccessful() {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var listInitial =  producersList.size();
        var producer = producersList.getFirst();
        producerRepository.delete(producer);
        Assertions.assertThat(producersList).hasSize(listInitial - 1).isNotEmpty().doesNotContain(producer);
    }

    @Test
    void update_UpdatedProducer_WhenSuccessful() {
        BDDMockito.when(producerData.getProducers()).thenReturn(producersList);
        var listInitial =  producersList.size();
        String newName = "newName";
        var producer = producersList.getFirst();

        var updatedProducer = Producer.builder()
                .id(producer.getId())
                .name(newName)
                .build();
        producerRepository.update(updatedProducer);

        var producerById = producerRepository.findById(producer.getId());
        Assertions.assertThat(producersList).contains(updatedProducer);
        Assertions.assertThat(producerById).isPresent().get().usingRecursiveComparison().isEqualTo(updatedProducer);
        Assertions.assertThat(producersList).hasSize(listInitial);
    }


}
