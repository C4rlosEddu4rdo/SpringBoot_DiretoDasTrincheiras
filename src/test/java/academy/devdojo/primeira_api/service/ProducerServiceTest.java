package academy.devdojo.primeira_api.service;

import academy.devdojo.primeira_api.commons.ProducersUtils;
import academy.devdojo.primeira_api.domain.Producer;
import academy.devdojo.primeira_api.repository.ProducerRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ProducerServiceTest {
    @InjectMocks
    private ProducerService producerService;
    @Mock
    private ProducerRepository producerRepository;
    private final ProducersUtils producersUtils = new ProducersUtils();
    private List<Producer> producersList = new ArrayList<>();

    @BeforeEach
    void init() {
        producersList = producersUtils.newListProducers();
    }

    @Test
    void findAll_ReturnListOfProducers_WhenArgumentIsNull() {
        BDDMockito.when(producerRepository.listAll()).thenReturn(producersList);
        var producers = producerService.findAll(null);
        Assertions.assertThat(producers).isNotNull().hasSameElementsAs(producersList);
    }

    @Test
    void findAll_ReturnEmptyList_WhenProducerIsNotFound() {
        String notFound = "Not Found";
        BDDMockito.when(producerRepository.findByName(notFound)).thenReturn(Collections.emptyList());
        var producers = producerService.findAll(notFound);
        Assertions.assertThat(producers).isNotNull().isEmpty();
    }

    @Test
    void findAll_ReturnListOfOnlyOneOrMoreProducers_WhenIsFound() {
        var firstProducer = producersList.getFirst();
        var expectedListNameProducers = producersList.stream().filter(producer -> producer.getName().equals(firstProducer.getName())).toList();
        BDDMockito.when(producerRepository.findByName(firstProducer.getName())).thenReturn(expectedListNameProducers);
        var producers = producerService.findAll(firstProducer.getName());
        Assertions.assertThat(producers).isNotNull().hasSameElementsAs(expectedListNameProducers);
    }

    @Test
    void findById_ReturnProducer_WhenSuccessful() {
        var firstProducer = producersList.getFirst();
        BDDMockito.when(producerRepository.findById(firstProducer.getId())).thenReturn(Optional.of(firstProducer));
        var producers = producerService.findByIdOrElseThrow(firstProducer.getId());
        Assertions.assertThat(producers).isEqualTo(firstProducer);
    }

    @Test
    void findById_ThrownResponseStatusException_WhenProducerNotFound() {
        var firstProducer = producersList.getFirst();
        BDDMockito.when(producerRepository.findById(firstProducer.getId())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> producerService.findByIdOrElseThrow(firstProducer.getId())).isInstanceOf(ResponseStatusException.class)
                .withMessageContaining("ID not exists");
    }

    @Test
    void save_CreateNewProducer_WhenSuccessful() {
        var producerSave = producersUtils.newProducerSave();
        BDDMockito.when(producerRepository.save(producerSave)).thenReturn(producerSave);
        var save = producerService.save(producerSave);
        Assertions.assertThat(save).isEqualTo(producerSave).hasNoNullFieldsOrProperties();
    }

    @Test
    void delete_RemoveProducer_WhenSuccessful() {
        var firstProducer = producersList.getFirst();
        BDDMockito.when(producerRepository.findById(firstProducer.getId())).thenReturn(Optional.of(firstProducer));
        Assertions.assertThatNoException().isThrownBy(() -> producerService.delete(firstProducer.getId()));
        BDDMockito.then(producerRepository).should().delete(firstProducer);
    }

    @Test
    void delete_ThrownResponseStatusException_WhenProducerNotFound() {
        var firstProducer = producersList.getFirst();
        BDDMockito.when(producerRepository.findById(firstProducer.getId())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> producerService.delete(firstProducer.getId())).isInstanceOf(ResponseStatusException.class);
        BDDMockito.then(producerRepository).shouldHaveNoMoreInteractions();
    }

    @Test
    void update_UpdateProducer_WhenSuccessful() {
        String newName = "newName";
        var firstProducer = producersList.getFirst();
        var updateProducer = Producer.builder().id(firstProducer.getId()).name(newName).build();
        BDDMockito.when(producerRepository.findById(firstProducer.getId())).thenReturn(Optional.of(firstProducer));
        Assertions.assertThatNoException().isThrownBy(() -> producerService.update(updateProducer));
        BDDMockito.then(producerRepository).should().update(ArgumentMatchers.argThat(producer -> producer.getId().equals(firstProducer.getId())
                && producer.getName().equals(newName) && producer.getCreatedAt().equals(firstProducer.getCreatedAt())));

    }

    @Test
    void update_ThrownResponseStatusException_WhenProducerNotFound() {
        var firstProducer = producersList.getFirst();
        BDDMockito.when(producerRepository.findById(firstProducer.getId())).thenReturn(Optional.empty());
        Assertions.assertThatException().isThrownBy(() -> producerService.update(firstProducer)).isInstanceOf(ResponseStatusException.class);
        BDDMockito.then(producerRepository).shouldHaveNoMoreInteractions();
    }

}
